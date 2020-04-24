<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { toDate, toTime } from '../common.js'
  import { version, lastCheck, allowReload, user, server, select, ideaId, requestReload } from '../store.js'
  import { notifier } from '@beyonk/svelte-notifications'
  import Textfield from '../components/Textfield.svelte'
  import Textarea from '../components/Textarea.svelte'

  let serverVersion = 'N/A';
	if ($allowReload == null) {
		allowReload.set(true);
	}

  let elm;
  let val;
  let id = null;
  let title = null;
  let join = null;
  let duration = "1.0";
  let description = null;
  let payment = null;
  let eventDate = null;
  let eventTime = null;
  let data = null;

  let durations = [
  	{ id: "0.5", value: "0.5" },
  	{ id: "1.0", value: "1.0" },
  	{ id: "1.5", value: "1.5" },
    { id: "2.0", value: "2.0" },
    { id: "2.5", value: "2.5" },
    { id: "3.0", value: "3.0" }
  ];

  onMount(function() {
    // Try to see if someone hit the reload button on the browser
    if ($server == null) {
      // Request a reload the application from the server!
      requestReload.set(true);
      goto('/');
    }

    checkVersion();
    getUser();
    if ($select != null) {
      id = $select;
      getEvent();
    } else if ($ideaId != null) {
      id = $ideaId;
      getIdea();
    }
    focus();
  });

  const checkVersion = async () => {
		// Retrieve the version from the server
		const response = await fetch( $server + '/api/version', {
			withCredentials: true
		});
		if (response.ok) {
			const json = await response.json();
			serverVersion = json.version;
		}

		if ($version != serverVersion) {
			console.log('IDEA : New version available : ', serverVersion);
			console.log('IDEA : Do we allow reloading : ', $allowReload);
			if ($allowReload || serverVersion != $lastCheck) {
				reload_dialog();
			} else {
				console.log('Reloading suppressed ....');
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

  const getEvent = async () => {
    var url;
    url = $server + '/api/event/' + $select;
    const response = await fetch( url, {
      method: "get",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    });
    if ( ! response.ok) {
      notifier.danger('Retrieval of event failed');
    } else {
      data = await response.json();
      id = data.eventId;
      title = data.title;
      join = data.join;
      description = data.description;
      eventDate = toDate(data.eventDate);
      eventTime = toTime(data.eventDate);
      duration = data.duration.toFixed(1);
      payment = data.payment;

      // Only retrieve a given event once
      select.set(null);
    }
  }

  const getIdea = async () => {
    var url;
    url = $server + '/api/idea/' + $ideaId;
    const response = await fetch( url, {
      method: "get",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    });
    if ( ! response.ok) {
      notifier.danger('Retrieval of idea failed');
    } else {
      data = await response.json();
      id = data.ideaId;
      title = "";
      join = "";
      payment = "";
      description = data.description;
      description += '\n\n' + data.notes;
    }
  }

  const addEvent = async () => {
    var json = JSON.stringify({
      title: title,
      eventDate: eventDate,
      eventTime: eventTime,
      duration: duration,
      description: description,
      join: join,
      payment: payment
    });

    const response = await fetch( $server + '/api/event/add', {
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
      notifier.warning('Add of Event failed');
    } else {
      var stuff = await response.json();
      notifier.success('Successfully added Event ' + stuff.eventId);
      select.set(stuff.eventId);
      goto("/view");
    }
  }

  const updateEvent = async () => {
    if (eventDate == null || eventTime == null) {
      notifier.danger('Event date or time missing');
    } else {
      var json = JSON.stringify({
        title: title,
        eventDate: eventDate,
        eventTime: eventTime,
        duration: duration,
        description: description,
        join: join,
        payment: payment
      });

      const response = await fetch( '/api/event/update/' + id, {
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
        notifier.warning('Update of Event failed');
      } else {
        select.set(id);
        goto('/view');
      }
    }
  }

    const deleteEvent = async () => {
  	  const response = await fetch( $server + '/api/event/' + id, {
        method: "delete",
  			withCredentials: true
  		});
      if ( ! response.ok) {
        notifier.warning('Event not deleted.');
      }
      goto('/');
  	}

  function clear() {
    data = null;
    id = null;
    title = null;
    join = null;
    description = null;
    payment = null;
    eventDate = null;
    eventTime = null;
    duration = "1.0";
    focus();
  }

  function clearAll() {
    clear();
    select.set(null);
  }

  // Dialog support (start)
	const deleteButton = async () => {
    closeDialog();
    deleteEvent();
	}

	function closeDialog() {
		var el = document.getElementById("delete_dialog");
		if (el) el.style.visibility = "hidden";
	}

	function dialogButton() {
		var el = document.getElementById("delete_dialog");
		if (el) el.style.visibility = "visible";
	}
  // Dialog support (end)

  function reload_dialog() {
		var el = document.getElementById("reload_dialog");
		if (el) el.style.visibility = "visible";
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

		// Request a reload the application from the server!
    requestReload.set(true);
    goto('/');
	}
</script>

<svelte:head>
	<title>Add/Modify</title>
</svelte:head>

<h1>Add/Modify Event</h1>

{#if $user && $user.anonymous != true}

<p> Enter your event information. The only field that is optional is the "Payment"
field, and if left empty will result in no information provided to the attendees
regarding how to pay, thus implying it is a free presentation.</p>

<div class=presentation>
  <Textfield label="Title" lwidth="100px" vwidth="300px" bind:value={title} focused
             help="Enter a brief title for your talk."/>
  <div class=block>
    <div class=label>Date</div>
    <input id="eventDate" type="date" bind:value={eventDate}>
  </div>
  <div class=block>
    <div class=label>Time</div>
    <input id="eventDate" type="time" bind:value={eventTime}>
  </div>
  <div class=block>
    <div class=label>Duration</div>
    <select bind:value={duration}>
    	{#each durations as option}
    		<option value={option.id}>{option.value}</option>
    	{/each}
    </select>
  </div>
  <p></p>
  <Textarea label="Description" vwidth="300px" vheight="100px" bind:value={description}
            help="Give details regarding what you want to present to those who join your presentation."/>
  <p></p>
  <Textarea label="Join" lwidth="100px" vwidth="300px" bind:value={join}
            help="Details on how to join your presentation, including URLs, if any."/>
  <p></p>
  <Textfield label="Payment" lwidth="100px" vwidth="300px" bind:value={payment}
             help="Explain how you wish to be paid."/>
</div>

<div class=buttons>
  {#if data && $ideaId == null}
  <button type="button" on:click={updateEvent.bind()}>Update</button>
  <button type="button" on:click={clearAll.bind()}>Clear</button>
  &nbsp;&nbsp;
  <button type="button" on:click={dialogButton.bind()}>Delete</button>
  {:else}
  <button type="button" on:click={addEvent.bind()}>Add</button>
  <button type="button" on:click={clearAll.bind()}>Clear</button>
  {/if}
</div>

<div id="delete_dialog" class="dialog">
  <div>
    <p>Are you sure you want to delete this event?</p>
    <button class=dialogButton on:click={closeDialog.bind()}>Cancel</button>
    <button class=dialogButton on:click={deleteButton.bind()}>Delete</button>
  </div>
</div>

<div id="reload_dialog" class="dialog">
  <div>
    <p>A new version ({serverVersion}) of the server has been detected.</p>
    <p>Do you want to force the reload of your browser?.</p>
    <button class=dialog-button on:click={noButton.bind()}>No</button>
    <button class=dialog-button on:click={yesButton.bind()}>Yes</button>
  </div>
</div>

{:else}

<p> You are not logged in as an administrative user. Therefore, you are not
granted management rights. Contact dfrye@planez.co if you feel you are getting
this message in error. </p>
{/if}

<style>
.presentation {
  height: auto;
  padding-top: 10px;
}
.block {
  margin-top: 10px;
}
.label    {
    float: left;
    text-align: left;
    right-margin: 10px;
    width: 100px;
}
.buttons {
  margin-top: 20px;
  margin-left: 100px;
}

.dialogButton {
  padding-right: 10px;
  padding-left: 10px;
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
</style>
