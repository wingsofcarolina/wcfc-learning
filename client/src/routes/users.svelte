<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select, ideaId } from '../store.js'
  import Separator from '../components/Separator.svelte'
  import User from '../components/User.svelte'

  let data = null;
  let targetId = null;

  onMount(function() {
    getUsers();
  });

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

  const resetPassword = async () => {
    var json = JSON.stringify({
      userId: targetId
    });
    const response = await fetch( $server + '/api/user/reset', {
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
      notifier.warning('Password reset for user failed.');
    } else {
      notifier.success('Password reset for user succeeded.');
    }
  }

  const approveRegistration = async () => {
    var json = JSON.stringify({
      userId: targetId
    });
    const response = await fetch( $server + '/api/user/approve', {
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
      notifier.warning('Registration approval for user failed.');
    } else {
      notifier.success('Registration approval for user succeeded.');
    }
  }

  function handleIdeaEvent(event) {
    let action = event.detail.action;
    targetId = event.detail.id;
    if (action == 'resetPassword') {
      resetPassword();
    } else if (action == 'approval') {
      approveRegistration();
    }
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

<style>
.users {}
</style>
