<script>
  import { onMount } from 'svelte';
  import { user } from '../store.js'
	import { goto } from '@sapper/app';
  import { NotificationDisplay, notifier } from '@beyonk/svelte-notifications'

	export let segment;

  const home = async () => {
    goto('/');
  }

  const login = async () => {
    goto('/login');
  }

	const logout = async () => {
		const response = await fetch( '/api/user/logout', {
			method: "post",
			withCredentials: true,
			headers: {
				'Accept': 'application/json'
			}
		});
		user.set(null);
		goto('/');
	}

  function username() {
		var value = $user.email.substring(0, $user.email.indexOf('@'));
		return value;
	}
</script>

<div class="banner">
  <div class=branding>
    <div class=logo on:click={home.bind()}><img src=/WCFC-logo.jpg alt="WCFC"></div>
    <div class=title>Wings of Carolina Learning Center</div>
  </div>
  {#if $user && $user.anonymous != true}
    <div class="log-in-out nav_button" on:click={logout.bind()}>{username()}</div>
  {:else}
    <div class="log-in-out nav_button" on:click={login.bind()}>instructor login/register</div>
  {/if}
</div>
<div class="nav">
	<div class="left"><a class:selected='{segment === undefined}' href='.'>home</a></div>
  <div class="left"><a class:selected='{segment === "search"}' href='search'>search</a></div>
  {#if $user && $user.admin == true}
    <div class="left"><a class:selected='{segment === "edit"}' href='edit'>add/edit</a></div>
	{/if}

  <div class="left spacer">&#124;&#124;</div>

  <div class="left"><a class:selected='{segment === "ideas"}' href='ideas'>ideas</a></div>

  <div class="left spacer">&#124;&#124;</div>

  <div class="left"><a class:selected='{segment === "about"}' href='about'>about</a></div>
	{#if $user && $user.anonymous != true}
    <div class="right"><a class:selected='{segment === "profile"}' href='profile'>profile</a></div>
      {#if $user && $user.admin == true}
      <div class="right"><a class:selected='{segment === "broadcast"}' href='broadcast'>broadcast</a></div>
      <div class="right"><a class:selected='{segment === "users"}' href='users'>users</a></div>
      <div class="right"><a class:selected='{segment === "login"}' href='login'>register</a></div>
      {/if}
	{/if}
  <NotificationDisplay />
</div>


<style>
  .logo {
    float:left;
    padding:10px;
    padding-right:30px;
    cursor: pointer;
  }
  .title {
    float:right;
    margin-top:10px;
  }
	.nav {
		border-bottom: 2px solid rgba(255,62,0,0.2);
		font-weight: 300;
		padding: 0 1em;
		height:100%;
		margin: 0;
		background: #ffffff;
	}
  .banner {
    display:inline-block;
    vertical-align: middle;
    font-size: 2em;
    font-weight: 300;
    text-align: top;
    width: 100%;
  }
	/* clearfix */
	.nav::after {
		content: '';
		display: block;
		clear: both;
	}
  .spacer {
    width: 30px;
    text-align: center;
    vertical-align: bottom;
    text-decoration: none;
    padding: 1em 0.5em;
    display: block;
  }
	.left {
		display: block;
		float: left;
		color: #114444;
		text-decoration: none;
	}
	.right {
		display: block;
		float: right;
		color: #114444;
		text-decoration: none;
	}
	.selected {
		position: relative;
		display: inline-block;
	}
	.selected::after {
		position: absolute;
		content: '';
		width: calc(100% - 1em);
		height: 2px;
		background-color: rgb(255,62,0);
		display: block;
		bottom: -1px;
	}
	.nav_button {
		text-decoration: none;
		padding: 1em 0.5em;
		display: block;
		cursor: pointer;
	}
  .branding {
    display: inline-block;
  }
  .log-in-out {
    position: relative;
    float: right;
    font-size: 16px;
    font-weight: 300;
    margin-top: 5px;
    margin-right: 15px;
    text-align: top;
  }
	a {
		text-decoration: none;
		padding: 1em 0.5em;
		display: block;
	}
</style>
