<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select } from '../store.js'
  import anchorme from 'anchorme'
  import Separator from '../components/Separator.svelte'
  import { getSanitizingConverter } from 'pagedown';

  let data;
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
      data = await response.json();
    }
  }

  const deleteEvent = async () => {
	  const response = await fetch( $server + '/api/event/' + data.eventId, {
      method: "delete",
			withCredentials: true
		});
    if ( ! response.ok) {
      notifier.warning('Event not deleted.');
    }
    goto('/');
	}

  const editEvent = async () => {
    select.set(data.eventId);
    goto('/edit');
  }

  // Dialog support (start)
	const deleteButton = async () => {
    closeDialog();
    deleteEvent();
	}

	function closeDialog() {
		var el = document.getElementById("dialog");
		if (el) el.style.visibility = "hidden";
	}

	function dialogButton() {
		var el = document.getElementById("dialog");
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
</script>

<div class=presentation>
  {#if data}
    <h1>{@html convert(data.title)}</h1>
    <div class="presented">Presented on
        <span id="date">{toDate(data.eventDate)}</span> at
        <span id="date">{toTime(data.eventDate)}</span>
        by <span id="presenter">{data.presenter.name}</span>
    </div>

    <div class="duration_box">
      <div class="duration">
        <b>Duration :</b> {data.duration}
        {#if data.duration > 1.0}
          hours
        {:else}
          hour
        {/if}
      </div>
    </div>

    <div class="description_box">
      <b>Description :</b><br>
      <div class="description">
        {@html anchorme(converter.makeHtml(data.description))}
      </div>
    </div>

    <div class="join_box">
      <b>Join :</b><br>
      <div class="join">
        {#if data.join}
          {@html anchorme(converter.makeHtml(data.join))}
        {:else}
          Not specified.
        {/if}
      </div>
    </div>

    <div class="payment_box">
      <b>Payment :</b><br>
      {#if data.payment}
        <div class="payment">{@html anchorme(data.payment)}</div>
      {:else}
        Not specified.
      {/if}
    </div>

    {#if $user && ($user.admin == true || $user.userId == data.presenter.userId)}
      <div class=buttons>
        {#if data}
        <button type="button" on:click={editEvent.bind()}>Edit</button>
        <button type="button" on:click={dialogButton.bind()}>Delete</button>
        {/if}
      </div>
    {/if}
  {/if}

  <div id="dialog">
    <div>
      <p>Are you sure you want to delete this event?</p>
      <button class=dialogButton on:click={closeDialog.bind()}>Cancel</button>
      <button class=dialogButton on:click={deleteButton.bind()}>Delete</button>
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
