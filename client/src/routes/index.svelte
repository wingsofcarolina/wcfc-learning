<script>
	import { onMount } from 'svelte'
	import { goto } from '@sapper/app'
	import { notifier } from '@beyonk/svelte-notifications'
	import { convert, inTheFuture, jsDate } from '../common.js'
	import { version, lastCheck, allowReload, requestReload, user, server, select, ideaId } from '../store.js'
	import anchorme from 'anchorme'
	import { getSanitizingConverter } from 'pagedown'
	import Event from '../components/Event.svelte'
	import EventNote from '../components/EventNote.svelte'
	import Cookies from 'js-cookie'

	let serverVersion = 'N/A';
	if ($allowReload == null) {
		allowReload.set(true);
	}
	if ($requestReload == null) {
		requestReload.set(false);
	}

	var converter = getSanitizingConverter();

	$: data = null;
  $: reverseData = null;

	let id = null;
	var show = false;
	let formatted = '';
	let imageFile = null;

	let target = null;
	let targetId = null;
	let targetNotes = null;

	// When this page is mounted set the global server
	// value, get a event, and then also get the
	// currently active user (or "Anonymous" if nobody
	// is logged in).
	onMount(async () => {
		if ($requestReload == true) {
			// Reload the application from the server!
			location.reload(true);
		}
		console.log('Tracker : ', Cookies.get('wcfc.tracking.token'));
		server.set(''); // http://localhost:9321
		getVersion();
		getEvents();
		getUser();
		select.set(null);
		cookieWarning();
	});

	const getVersion = async () => {
		// Retrieve the version from the server
		const response = await fetch( $server + '/api/version', {
			withCredentials: true
		});
		if (response.ok) {
			const json = await response.json();
			serverVersion = json.version;
		}

		// Only set the version once per launch
		// of the application. After that, we just do
		// version checks
		if ($version == null) {
			version.set(serverVersion);
		} else {
			if ($version != serverVersion) {
				if ($allowReload || serverVersion != $lastCheck) {
					reload_dialog();
				} else {
					console.log('Reloading suppressed ....');
				}
			}
		}
		lastCheck.set(serverVersion);
	}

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
    url = $server + '/api/event/all';
    const response = await fetch( url, {
      method: "get",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    });
    if ( ! response.ok) {
      notifier.danger('Generation of event list failed');
    } else {
      data = await response.json();
			// Now create a reverse-sorted copy
		  reverseData = data.slice().sort((a, b) => jsDate(b.eventDate) - jsDate(a.eventDate));
    }
  }

	const getEvent = async () => {
    var url;
    url = $server + '/api/event/' + targetId;
    const response = await fetch( url, {
      method: "get",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    });
    if ( ! response.ok) {
      notifier.danger('Fetch of selected event failed');
    } else {
      target = await response.json();
			targetNotes = anchorme(convert(target.notes));
    }
  }

	function noButton() {
		var el = document.getElementById("reload_dialog");
		if (el) el.style.visibility = "hidden";
		allowReload.set(false);
		console.log('Suppressing reload, allowReload = ', $allowReload);
	}

	function yesButton() {
		var el = document.getElementById("reload_dialog");
		if (el) el.style.visibility = "hidden";

		// Reload the application from the server!
		location.reload(true);
	}

	function dismissButton() {
		var el = document.getElementById("note_dialog");
		if (el) el.style.visibility = "hidden";
	}

	function reload_dialog() {
		var el = document.getElementById("reload_dialog");
		if (el) el.style.visibility = "visible";
	}

	async function handleIdeaEvent(event) {
    let action = event.detail.action;
    targetId = event.detail.id;
    if (targetId != null && action == 'showNote') {
      await getEvent();
  		var el = document.getElementById("note_dialog");
  		if (el) el.style.visibility = "visible";
    }
	}

	function cookieWarning() {
		if (localStorage.getItem('cookieSeen') != 'shown') {
			var el = document.getElementById('cookie-banner');
			if (el) el.style.visibility = "visible";
		  localStorage.setItem('cookieSeen', 'shown')
		}
	}

	function acceptCookie() {
		var el = document.getElementById('cookie-banner');
		//if (el) el.style.visibility = "hidden";
		var fadeEffect = setInterval(function () {
				if (!el.style.opacity) {
						el.style.opacity = 1;
				}
				if (el.style.opacity > 0) {
						el.style.opacity -= 0.1;
				} else {
						clearInterval(fadeEffect);
				}
		}, 200);
	}
</script>

<svelte:head>
	<title>WCFC Events</title>
</svelte:head>

<div class=heading1>
	<div class=h1_text>Upcoming Events</div>
	<div class=refresh_button on:click={getEvents.bind()}>
		<img alt=Refresh src=icons8-refresh-24.png>
	</div>
</div>

<div class="presentation">
	{#if data}
	<div class=events>
		<Event header />
		{#each data as event }
			{#if inTheFuture(event)}
				<Event event={event} on:message={handleIdeaEvent} />
			{/if}
		{/each}
	</div>

	<div class=heading2>
		<div class=h2_text>Past Events</div>
	</div>

	<div class=events>
		<Event header />
		{#each reverseData as event }
			{#if ! inTheFuture(event)}
				<Event event={event} on:message={handleIdeaEvent} />
			{/if}
		{/each}
	</div>

	{/if}

	<div id="reload_dialog" class="dialog">
	  <div>
			<p>A new version ({serverVersion}) of the server has been detected.</p>
			<p>Do you want to force the reload of your browser?.</p>
			<button class=dialog-button on:click={noButton.bind()}>No</button>
			<button class=dialog-button on:click={yesButton.bind()}>Yes</button>
	  </div>
	</div>

	<div id="note_dialog" class="dialog">
		<div>
			<p>These are the notes for event {targetId}.</p>
			<EventNote id={targetId} notes={targetNotes} />
			<button class=dialog-button on:click={dismissButton.bind()}>Dismiss</button>
		</div>
	</div>

	<div id='cookie-banner' class='cookie-banner'>
	<p>
	    By using this website, you agree to our
	    <a href='about'>cookie policy</a>
	  </p>
	<button class='close' on:click={acceptCookie.bind()}>&times;</button>
	</div>
</div>

<style>
	button {
		text-align: center;
	}

	@media (min-width: 480px) {
	}

	.h1_text {
		font-size: 2em;
		margin: 0 0 0.5em 0;
		font-weight: 400;
		line-height: 1.2;
		display: inline;
	}
	.h2_text {
		font-size: 1.5em;
		margin: 0 0 0.5em 0;
		font-weight: 400;
		line-height: 1.2;
		display: inline;
	}
	.heading2 {
		margin-top: 50px;
	}
	.refresh_button {
		cursor: pointer;
		display: inline;
		float: right;
		vertical-align: bottom;
	}

	.dialog {
		visibility: hidden;
		position: fixed;
		left: 0;
		top: 0;
		width: 100%;
		height: 100%;
		text-align: center;
		z-index: 1000;
	}
	.dialog div {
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
	  margin-left: 10px;
	  margin-right: 10px;
	}

	.cookie-banner {
		visibility: hidden;
  	position: fixed;
	  bottom: 60px;
	  left: 10%;
	  right: 10%;
	  width: 80%;
	  padding: 5px 14px;
	  display: flex;
	  align-items: center;
	  justify-content: space-between;
	  background-color: #eee;
	  border-radius: 5px;
	  box-shadow: 0 0 2px 1px rgba(0, 0, 0, 0.2);
	}
	.close {
	  height: 20px;
	  background-color: #777;
	  border: none;
	  color: white;
	  border-radius: 2px;
	  cursor: pointer;
	}
</style>
