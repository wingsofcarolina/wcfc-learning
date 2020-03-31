<script>
  import { user, server } from '../store.js'
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import Textfield from '../components/Textfield.svelte'
  import Separator from '../components/Separator.svelte'

  let elm;
  let show = false;
  let email = "";
  let password = "";
  let name = "";
  let remail = "";
  let rpassword = "";
  let verify = "";

  const login = async () => {
  	var json = JSON.stringify({
  		email: email,
  		password: password
  	});
  	const response = await fetch( $server + '/api/user/login', {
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
      notifier.warning('User not found.');
    } else {
      const u = await response.json();
      user.set(u);
      goto('/');
    }
  }

  const register = async () => {
    if (rpassword != verify) {
      notifier.danger('Passwords don\'t match. Try again.');
    } else {
    	var json = JSON.stringify({
        name: name,
    		email: remail,
    		password: rpassword,
        verify: verify
    	});
    	const response = await fetch( $server + '/api/user/register', {
    	  method: "post",
        withCredentials: true,
    	  headers: {
    	    'Accept': 'application/json',
    	    'Content-Type': 'application/json'
    	  },
    	  //make sure to serialize your JSON body
    	  body: json
    	});
      show = true;
    }
  }

</script>

<svelte:head>
	<title>Login / Register</title>
</svelte:head>

<h1>Login / Register</h1>

{#if show != true}
<p> Use of this service is free at this time, but I would like to track those
people who are using the service. Please register, or if you have already registered
please log in. </p>

<h2>Login</h2>
<Textfield label="Email" width=100px bind:value={email} focused/>
<Textfield label="Password" width=100px bind:value={password} password/>
<button type="button" on:click={login.bind()}>Submit</button>

<Separator/>

<h2>Register</h2>
<Textfield label="Full Name" width=100px bind:value={name}/>
<p></p>
<Textfield label="Email" width=100px bind:value={remail}/>
<Textfield label="Password" width=100px bind:value={rpassword} password/>
<Textfield label="Verify" width=100px bind:value={verify} password/>
<button type="button" on:click={register.bind()}>Register</button>

{:else}

<div class=notification>
Your registration has been submitted, and you should receive an email at the
address you supplied during registration. There will be a validation link in
that email. Click on that validation link and you will be automatically verified,
logged in, and directed to the question/answer page. <p>
You can close this browser tab now, as a new one will be opened upon validation
of your registration. <p>
Welcome! <p>
</div>
{/if}

<style>
.notification {
  margin-top: 20px;
}
</style>
