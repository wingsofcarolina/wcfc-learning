<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select } from '../store.js'
  import Separator from '../components/Separator.svelte'

  let data;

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

  const modifyEvent = async () => {
    select.set(data.eventId);
    goto('/edit');
  }

  function toDate(ldt) {
    return ldt[1] + "/" + ldt[2] + "/" + ldt[0];
  }
  function toTime(ldt) {
    if (ldt[4] < 10) {
      return ldt[3] + ':0' + ldt[4];
    } else {
      return ldt[3] + ':' + ldt[4];
    }
  }
  function toDateTime(ldt) {
    return toDate(ldt) + "  " + toTime(ldt);
  }
</script>

{#if data}
<h1>{data.title}</h1>
<div class="presented">Presented on
    <span id="date">{toDate(data.eventDate)}</span> at
    <span id="date">{toTime(data.eventDate)}</span>
    by <span id="owner">{data.owner.name}</span>
</div>
<div class="description_box">
  <b>Description :</b><br>
  <div class="description">{data.description}</div>
</div>

<div class="join_box">
  <b>Join :</b><br>
  <div class="join">
    {#if data.join}
      {data.join}
    {:else}
      Not specified.
    {/if}
  </div>
</div>

<div class="payment_box">
  <b>Payment :</b><br>
  <div class="payment">{data.payment}</div>
</div>
{/if}

{#if (data && $user) && ($user.userId == data.owner.userId)}
<div class=buttons>
{#if data}
<button type="button" on:click={modifyEvent.bind()}>Modify Your Event</button>
{/if}
</div>{/if}

<style>
.presented {
  margin-bottom: 10px;
}
.description_box {
  margin: 10px;
}
.join_box {
  margin: 10px;
}
.payment_box {
  margin: 10px;
}
.buttons {
  margin-top: 20px;
  margin-left: 100px;
}
#date {
  font-weight: bold;
}
#owner {
  font-weight: bold;
}
</style>
