<script>
	import { onMount } from 'svelte'
	import { goto } from '@sapper/app'
	import { notifier } from '@beyonk/svelte-notifications'
	import { checkCommon } from '../common.js'
	import { version, lastCheck, allowReload, requestReload, user, server, select, ideaId } from '../store.js'
	import anchorme from 'anchorme'
	import { getSanitizingConverter } from 'pagedown'
	import Event from '../components/Event.svelte'
	import EventNote from '../components/EventNote.svelte'

	let serverVersion = 'N/A';
	if ($allowReload == null) {
		allowReload.set(true);
	}
	if ($requestReload == null) {
		requestReload.set(false);
	}

	var converter = getSanitizingConverter();

	$: data = null;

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

		server.set(''); // http://localhost:9321
		getVersion();
		getEvents();
		getUser();
		select.set(null);
		checkCommon();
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
			console.log('Initial version is : ', $version);
		} else {
			if ($version != serverVersion) {
				console.log('New version available : ', serverVersion);
				console.log('Do we allow reloading : ', $allowReload);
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

	function convert(rawText) {
    let rawMarkup = converter.makeHtml(rawText);
    return rawMarkup.replace(/^(?:<p>)?(.*?)(?:<\/p>)?$/, "$1")
  }

	function jsDate(ldt) {
    let date = new Date(ldt[0],ldt[1]-1,ldt[2]);
    date.setHours(ldt[3]);
    date.setMinutes(ldt[4]);
    return date;
  }

  function inTheFuture(event) {
    let now = new Date();
    let eventDate = jsDate(event.eventDate);
    let eventEnd = eventDate;
    let hours = Math.floor(event.duration);
    eventEnd.setHours(eventEnd.getHours() + hours);
    if (hours != event.duration) {
      eventEnd.setMinutes(eventEnd.getMinutes() + 30);
    }
    return eventEnd > now;
  }
</script>

<svelte:head>
	<title>WCFC Events</title>
</svelte:head>

<div class=heading1>
	<div class=heading_text>Upcoming Events</div>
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

	<h2>Past Events</h2>
	<div class=events>
		<Event header />
		{#each data as event }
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
</div>

<style>
	h2 {
		margin-top: 20px;
	}

	button {
		text-align: center;
	}

	@media (min-width: 480px) {
	}

	.heading_text {
		font-size: 2em;
		margin: 0 0 0.5em 0;
		font-weight: 400;
		line-height: 1.2;
		display: inline;
	}
	.refresh_button {
		cursor: pointer;
		display: inline;
		float: right;
		vertical-align: bottom;
	}

	.dialog {
		visibility: hidden;
		position: absolute;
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
</style>
