<script>
  import { user, server } from '../store.js'
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import Textfield from '../components/Textfield.svelte'
  import Separator from '../components/Separator.svelte'

  let elm;
  let showReset = false;
  let showRegistered = false;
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
      if (response.status == 403) {
        notifier.danger('User not yet validated.');
      } else {
        notifier.danger('Problem encountered during login.');
      }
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
      if ( ! response.ok) {
        notifier.danger('Problem encountered during registration.');
      } else {
        showRegistered = true;
      }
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

  function validateEmail(email) {
      var re = /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
      return re.test(String(email).toLowerCase());
  }
</script>

<svelte:head>
	<title>Login / Register</title>
</svelte:head>

<h1>Login / Register</h1>

{#if !showReset && !showRegistered}
  <p> You do NOT require a login to view Events and their details. In general,
  only <i>WCFC instructors</i> have any need to be registered with the Learning
  Center, though there may be exceptions. </p>

  <h2>Login</h2>
  <Textfield label="Email" width=100px bind:value={email} focused/>
  <Textfield label="Password" width=100px bind:value={password} password/>
  <div class=buttons>
    <button type="button" on:click={login.bind()}>Submit</button>
  </div>
  <div class=reset on:click={passwordReset.bind()}>
    Forgot my password! Dang!
  </div>
  <Separator/>

  <h2>Register</h2>
  <p> Register with the system <em>ONLY if you intend to present</em> content
  to the members. Normal use of the system does not regire a login! </p>
  <Textfield label="Full Name" width=100px bind:value={name}/>
  <p></p>
  <Textfield label="Email" width=100px bind:value={remail}/>
  <Textfield label="Password" width=100px bind:value={rpassword} password/>
  <Textfield label="Verify" width=100px bind:value={verify} password/>

  <div class=buttons>
    <button type="button" on:click={register.bind()}>Register</button>
  </div>
{:else}
  {#if showRegistered == true}
    <div class=notification>
      <p> Your registration has been submitted for approval by the site administrators.
      You should receive an email at the address you supplied during registration once
      you are approved. </p>
      <p> There will be a validation link in that email. Click on that validation
      link and you will be automatically verified, logged in, and directed to the
      question/answer page. </p>
      <p> You can close this browser tab now, as a new one will be opened upon validation
      of your registration. <p>
      Welcome! <p>
    </div>
  {:else}
    <div class=notification>
      <p> Your password reset has been submitted. You should receive an email at
      the address you supplied. </p>
      <p> There will be a verification link in that email. Click on that verification
      link and your password will be reset to the system default. </p>
      <p> You can close this browser tab now, as a new one will be opened upon
      verification of your reset request. <p>
      Welcome! <p>
    </div>
  {/if}
{/if}

<style>
.notification {
  margin-top: 20px;
}
.buttons {
  margin-top: 20px;
  margin-left: 100px;
}
.reset {
  color: #c21929;
  font-style: italic;
  margin-top: 20px;
  margin-left: 100px;
  cursor: pointer;
}
</style>
