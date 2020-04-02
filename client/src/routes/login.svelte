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
  <p> If you wish to add events and/or ideas to the system, please log in. If you
  are not registered with the system, and therefore don't have a login, you can
  register below. You do NOT require a login to view Events and their details. In
  general, only <i>WCFC instructors</i> have any need to be registered with the
  Learning Center, though there may be exceptions. </p>

  <h2>Login</h2>
  <Textfield label="Email" width=100px bind:value={email} focused/>
  <Textfield label="Password" width=100px bind:value={password} password/>
  <div class=buttons>
    <button type="button" on:click={login.bind()}>Submit</button>
  </div>
  <Separator/>

  {#if $user && $user.admin == true}
    <h2>Register</h2>
    <p> Only registered and logged in users may add events or ideas to the system. If
    you wish to have those privileges please register.</p>

    <Textfield label="Full Name" width=100px bind:value={name}/>
    <p></p>
    <Textfield label="Email" width=100px bind:value={remail}/>
    <Textfield label="Password" width=100px bind:value={rpassword} password/>
    <Textfield label="Verify" width=100px bind:value={verify} password/>

    <div class=buttons>
      <button type="button" on:click={register.bind()}>Register</button>
    </div>
  {:else}
  <div class=notification>
    If you are an instructor with the Wings of Carolina Flying Club and wish to use
    this system to create and manage Events and Ideas, you must be registered first.
    This is generally limited to WCFC instructors, but others (board members, for
    instance) may request registration as well. Currently registration is handled
    by sending a request to <a href=mailto:dfrye@planez.co>Dwight Frye</a>. You
    will be registered and, upon registration, will receive a verification email
    at the email address provided in your request. Click on the link in that email
    to verify you have been registered correctly and your access will be enabled.
  </div>
  {/if}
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
.buttons {
  margin-top: 20px;
  margin-left: 100px;
}
</style>
