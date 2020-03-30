<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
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
		console.log(response);
    if ( ! response.ok) {
      error = 'Generation of event list failed';
    } else {
      data = await response.json();
			console.log(data);
    }
  }

  function toDate(ldt) {
    return ldt[1] + "/" + ldt[2] + "/" + ldt[0];
  }
  function toTime(ldt) {
    return ldt[3] + ':' + ldt[4];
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

<div class="payment_box">
<b>Payment :</b><br>
<div class="payment">{data.payment}</div>
</div>
{/if}

<style>
.presented {
  margin-bottom: 10px;
}
.description_box {
  margin: 10px;
}
.payment_box {
  margin: 10px;
}
#date {
  font-weight: bold;
}
#owner {
  font-weight: bold;
}
</style>
