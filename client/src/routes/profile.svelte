<script>
  import { onMount } from 'svelte';
  import { user, server } from '../store.js'
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import Textfield from '../components/Textfield.svelte'

  let password = "";
  let name = "";
  let email = "";
  let rpassword = "";
  let verify = "";

  // When this page is mounted set the global server
	// value, get a event, and then also get the
	// currently active user (or "Anonymous" if nobody
	// is logged in).
	onMount(async () => {
    name = $user.name;
    email = $user.email;
	});

  const updateUser = async () => {
    if (rpassword != verify) {
      notifier.danger('Passwords don\'t match. Try again.');
    } else {
    	var json = JSON.stringify({
        name: name,
    		password: rpassword,
        verify: verify
    	});
    	const response = await fetch( $server + '/api/user/update', {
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
        notifier.danger('User update request failed');
      } else {
        goto('/');
      }

    }
  }

</script>

<svelte:head>
	<title>Update Profile</title>
</svelte:head>

<h1>Update Profile</h1>

<p> Currently the only thing you can modify in your profile is your name
and your password. Time will tell if that changes or not.  </p>

<h2>Update</h2>
<Textfield label="Full Name" width=100px bind:value={name}/>
<p></p>

<Textfield label="Email" width=100px bind:value={email} readonly/>
<Textfield label="Password" width=100px bind:value={rpassword} password/>
<Textfield label="Verify" width=100px bind:value={verify} password/>

<div class="buttons">
  <button type="button" on:click={updateUser.bind()}>Update</button>
</div>

<style>
.buttons {
  margin-top: 20px;
  margin-left: 100px;
}
</style>
