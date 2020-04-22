<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select, ideaId, requestReload } from '../store.js'
  import Separator from '../components/Separator.svelte'
  import User from '../components/User.svelte'

  $: data = null;
  let email = null;
  let targetId = null;

  onMount(function() {
    server.set(''); // http://localhost:9321
    getUsers();
    getUser();
    select.set(null);
  });

  const getUser = async () => {
	  const response = await fetch( $server + '/api/user/current', {
			withCredentials: true
		});
		if (response.ok) {
		  const json = await response.json();
			user.set(json);
		} else {
      user.set(null);
    }
	}

  const getUsers = async () => {
    var url;
    url = $server + '/api/user/all';
    const response = await fetch( url, {
      method: "get",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    });
    if ( ! response.ok) {
      notifier.warning('Generation of user list failed');
    } else {
      data = await response.json();
    }
  }

  const passwordReset = async () => {
    if ( ! validateEmail(email)) {
      notifier.danger('Not a valid email address!');
    } else {
    	var json = JSON.stringify({
    		address: email
    	});
    	const response = await fetch( $server + '/api/user/resetrequest', {
    	  method: "post",
        withCredentials: true,
    	  headers: {
    	    'Accept': 'application/json',
    	    'Content-Type': 'application/json'
    	  },
    	  //make sure to serialize your JSON body
    	  body: json
    	});
      if ( ! response.ok) {
        notifier.warning('Problem encountered during registration.');
      } else {
        showReset = true;
      }
    }
  }

  function approveRegistration() {
    sendApproveOrDeny('approve');
  }
  function denyRegistration() {
    sendApproveOrDeny('deny');
  }
  const sendApproveOrDeny = async (action) => {
    var json = JSON.stringify({
      userId: targetId
    });
    const response = await fetch( $server + '/api/user/' + action, {
      method: "post",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      },
      //make sure to serialize your JSON body
      body: json
    });
    if ( ! response.ok) {
      if (action == "approve") {
        notifier.danger('Registration approval for user failed.');
      } else {
        notifier.danger('Registration denial for user failed.');
      }
    } else {
      if (action == "approve") {
        notifier.success('Registration approval for user succeeded.');
      } else {
        notifier.success('Registration denial for user succeeded.');
      }
    }
    getUsers();
  }

  function yesResponse() {
    var el = document.getElementById("dialog");
    if (el) el.style.visibility = "hidden";
    passwordReset();
  }
  function noResponse() {
    var el = document.getElementById("dialog");
    if (el) el.style.visibility = "hidden";
  }
  function handleIdeaEvent(event) {
    let action = event.detail.action;
    if (action == 'resetPassword') {
      email = event.detail.email;
      var el = document.getElementById("dialog");
  		if (el) el.style.visibility = "visible";
    } else if (action == 'approve') {
      targetId = event.detail.id;
      approveRegistration();
    } else if (action == 'deny') {
      targetId = event.detail.id;
      denyRegistration();
    }
	}

  function validateEmail(email) {
      var re = /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
      return re.test(String(email).toLowerCase());
  }
</script>

<svelte:head>
	<title>Users</title>
</svelte:head>

<h1>Users</h1>

{#if $user && $user.admin == true}
  {#if data}
    <div class=users>
      <User header />
      {#each data as entity }
        <User  on:message={handleIdeaEvent} entity={entity} />
      {/each}
    </div>
  {/if}
{:else}
  <p> What are you doing here? You aren't an administrator! Go back
  to pages that you are permitted to see. Go. Now. Shoo.
  </p>
  <p> If you feel you should be able to see the contents of this page,
  you can go argue your case with <a href=mailto:dfrye@planez.co>Dwight Frye</a>.
{/if}

<div id="dialog">
  <div>
    <p>Are you sure you want to reset this user's password?</p>
    <button class=dialog-button on:click={yesResponse.bind()}>Yes</button>
    <button class=dialog-button on:click={noResponse.bind()}>No</button>
  </div>
</div>

<style>
.users {}
#dialog {
  visibility: hidden;
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  text-align: center;
  z-index: 1000;
}
#dialog div {
  margin: 100px auto;
  background-color: #f2f2f2;
  border-radius: 10px;
  -webkit-border-radius: 10px;
  -moz-border-radius:  10px;
  border:1px solid #666666;
  padding:15px;
  text-align:center;
  font-weight: bold;
  font-size: 15px;
  border: 3px solid #cccccc;
  position: absolute;
  left: 50%;
  top: 100px;
  transform: translate(-50%, -50%);
  -ms-transform: translate(-50%, -50%);
  -webkit-transform: translate(-50%, -50%);
}
.dialog-button {
  margin-left: 5px;
  margin-right: 5px;
}
</style>
