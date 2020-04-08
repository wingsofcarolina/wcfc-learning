<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select } from '../store.js'
  import anchorme from 'anchorme'
  import Separator from '../components/Separator.svelte'
  import DialogTextarea from '../components/DialogTextarea.svelte'
  import { getSanitizingConverter } from 'pagedown';

  let event;
  let notes = null;
  var converter = getSanitizingConverter();

  // When this page is mounted set the global server
	// value, get a event, and then also get the
	// currently active user (or "Anonymous" if nobody
	// is logged in).
	onMount(async () => {
		getEvent();
	});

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
      notifier.danger('Generation of event list failed');
    } else {
      event = await response.json();
    }
  }

  const deleteEvent = async () => {
	  const response = await fetch( $server + '/api/event/' + event.eventId, {
      method: "delete",
			withCredentials: true
		});
    if ( ! response.ok) {
      notifier.warning('Event not deleted.');
    }
    goto('/');
	}

  const addNote = async () => {
    var json = JSON.stringify({
      notes: notes
    });

    const response = await fetch( $server + '/api/event/notes/' + event.eventId, {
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
      notifier.warning('Update of Event notes failed');
    } else {
      notifier.success('Successfully updated notes for Event ' + event.eventId);
    }
  }

  const editEvent = async () => {
    select.set(event.eventId);
    goto('/edit');
  }

  // Dialog support (start)
	const deleteButton = async () => {
    closeDeleteButton();
    deleteEvent();
	}

	function closeDeleteButton() {
		var el = document.getElementById("delete_dialog");
		if (el) el.style.visibility = "hidden";
	}

  function closeNotesButton() {
		var el = document.getElementById("notes_dialog");
		if (el) el.style.visibility = "hidden";
	}

  function saveNotesButton() {
		var el = document.getElementById("notes_dialog");
		if (el) el.style.visibility = "hidden";
    // Now push the notes to the server
    addNote();
	}

	function deleteDialogButton() {
		var el = document.getElementById("delete_dialog");
		if (el) el.style.visibility = "visible";
	}
  function notesDialogButton() {
    notes = event.notes;
		var el = document.getElementById("notes_dialog");
		if (el) el.style.visibility = "visible";
	}
  // Dialog support (end)

  function toDate(ldt) {
    if (ldt) {
      return ldt[0] + '-' + zeroPad(ldt[1]) + "-" + zeroPad(ldt[2]);
    }
    return null;
  }
  function toTime(ldt) {
    if (ldt) {
      return zeroPad(ldt[3]) + ':' + zeroPad(ldt[4]);
    }
    return null;
  }
  function zeroPad(value) {
    if (value < 10)
      return '0' + value;
    else
      return value;
  }
  function toDateTime(ldt) {
    if (ldt) {
      return toDate(ldt) + "  " + toTime(ldt);
    } else {
      return null;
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

<div class=presentation>
  {#if event}
    <h1>{@html convert(event.title)}</h1>
    <div class="presented">Presented on
        <span id="date">{toDate(event.eventDate)}</span> at
        <span id="date">{toTime(event.eventDate)}</span>
        by <span id="presenter">{event.presenter.name}</span>
    </div>

    <div class="duration_box">
      <div class="duration">
        <b>Duration :</b> {event.duration}
        {#if event.duration > 1.0}
          hours
        {:else}
          hour
        {/if}
      </div>
    </div>

    <div class="description_box">
      <b>Description :</b><br>
      <div class="description">
        {@html anchorme(converter.makeHtml(event.description))}
      </div>
    </div>

    <div class="join_box">
      <b>Join :</b><br>
      <div class="join">
        {#if event.join}
          {@html anchorme(converter.makeHtml(event.join))}
        {:else}
          Not specified.
        {/if}
      </div>
    </div>

    <div class="payment_box">
      <b>Payment :</b><br>
      {#if event.payment}
        <div class="payment">{@html anchorme(event.payment)}</div>
      {:else}
        Not specified.
      {/if}
    </div>

    {#if $user && ($user.admin == true || $user.userId == event.presenter.userId)}
      <div class=buttons>
        {#if event}
          {#if inTheFuture(event) == true}
            <button type="button" on:click={editEvent.bind()}>Edit</button>
            <button type="button" on:click={deleteDialogButton.bind()}>Delete</button>
          {:else}
            <button type="button" on:click={notesDialogButton.bind()}>Add/Update Past Event Notes</button>
          {/if}
        {/if}
      </div>
    {/if}
  {/if}

  <div id="delete_dialog" class="dialog">
    <div>
      <p>Are you sure you want to delete this event?</p>
      <button class=dialogButton on:click={closeDeleteButton.bind()}>Cancel</button>
      <button class=dialogButton on:click={deleteButton.bind()}>Delete</button>
    </div>
  </div>

  <div id="notes_dialog" class="dialog">
    <div>
      <p>Enter finalization notes for this event.</p>
      <DialogTextarea label="Notes" bind:value={notes} />
      <button class=dialogButton on:click={closeNotesButton.bind()}>Cancel</button>
      <button class=dialogButton on:click={saveNotesButton.bind()}>Save</button>
    </div>
  </div>

</div>

<style>
.presentation {
}
.presented {
  margin-bottom: 10px;
}
.description_box {
  margin: 10px;
}
.duration_box {
  margin: 10px;
}
.join_box {
  margin: 10px;
}
.payment_box {
  margin: 10px;
}
.buttons {
  margin-top: 10px;
  margin: 10px;
}
#date {
  font-weight: bold;
}
#presenter {
  font-weight: bold;
}

.dialogButton {
  padding-right: 10px;
  padding-left: 10px;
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
</style>
