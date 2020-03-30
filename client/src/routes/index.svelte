<script>
	import { onMount } from 'svelte';
	import { goto } from '@sapper/app';
	import { user, server, select } from '../store.js'
	import { getSanitizingConverter } from 'pagedown';
	import Event from '../components/Event.svelte'

	let feedback = "";
	let helper = null;

	var data = null;
	let id = null;
	var show = false;
	var converter = getSanitizingConverter();
	let formatted = '';
	let imageFile = null;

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

	const getEvents = async () => {
    var url;
    url = $server + '/api/events';
    const response = await fetch( url, {
      method: "get",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    });
		console.log(response);
    if ( ! response.ok) {
      error = 'Generation of event list failed';
    } else {
      data = await response.json();
			console.log(data);
    }
  }

	// When this page is mounted set the global server
	// value, get a event, and then also get the
	// currently active user (or "Anonymous" if nobody
	// is logged in).
	onMount(async () => {
		server.set(''); // http://localhost:9321
		getEvents();
		getUser();
	});

	// Notify the maintainer of some feedback entered
	// by a user in the feedback dialog.
	const notify = async () => {
		var el = document.getElementById("dialog");
		if (el) el.style.visibility = "hidden";
		if (user.anonymous == true) {
			helper = 'Anonymous';
		} else {
			helper = $user.name + " (" + $user.email + ")";
		}

		var json = JSON.stringify({
			id: id,
			name: helper,
			message: feedback
		});
		fetch( $server + '/api/message', {
		  method: "post",
		  headers: {
		    'Accept': 'application/json',
		    'Content-Type': 'application/json'
		  },
		  //make sure to serialize your JSON body
		  body: json
		});
	}

	function cancel() {
		var el = document.getElementById("dialog");
		if (el) el.style.visibility = "hidden";
	}

	function dialog() {
		if ($user && $user.admin == true) {
			select.set(id);
			goto('/manage');
	 	} else {
			feedback = "";
			helper = null;
			var el = document.getElementById("dialog");
			if (el) el.style.visibility = "visible";
		}
	}
</script>

<svelte:head>
	<title>WCFC Events</title>
</svelte:head>

<h1>Scheduled Events</h1>

<div class="presentation">
	{#if data}
	<div class=events>
	{#each data as event }
	<Event id={event.eventId} date={event.eventDate} owner={event.owner} title={event.title} />
	{/each}
	</div>
	{:else}
	<h2>There are no events scheduled at this time.</h2>
	{/if}

	<div id="dialog">
	  <div>
	    <p>What feedback do you have regarding this event?</p>
			<textarea rows="4" cols="40" bind:value={feedback}></textarea><p>
			<button on:click={cancel.bind()}>Cancel</button>
			<input type="submit" value="Submit" on:click={notify.bind()}>
	  </div>
	</div>
</div>

<style>
	button {
		text-align: center;
	}

	@media (min-width: 480px) {
		h1 {
			font-size: 2em;
		}
	}
	#dialog {
		visibility: hidden;
		position: absolute;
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
</style>
