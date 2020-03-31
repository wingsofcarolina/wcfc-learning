<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'
  import { notifier } from '@beyonk/svelte-notifications'
  import Datepicker from '../components/Datepicker.svelte'
  import Textfield from '../components/Textfield.svelte'
  import Textarea from '../components/Textarea.svelte'

  var options =  { year: 'numeric', month: '2-digit', day: '2-digit' };

  let elm;
  let val;
  let id = null;
  let title = null;
  let join = null;
  let description = null;
  let payment = null;
  let eventDate = null;
  let eventTime = null;
  let data = null;

  onMount(function() {
    getUser();
    if ($select != null) {
      id = $select;
      getEvent();
    }
    focus();
  });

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
      error = 'Retrieval of event failed';
    } else {
      data = await response.json();
      id = data.eventId;
      title = data.title;
      join = data.join;
      description = data.description;
      payment = data.payment;
    }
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
    focus();
  }

  function clearAll() {
    clear();
    select.set(null);
  }

  const addEvent = async () => {
    var json = JSON.stringify({
      title: title,
      eventDate: eventDate,
      eventTime: eventTime,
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
      select.set(stuff.eventId)
      goto("/view");
    }
  }

  const deleteEvent = async () => {
	  const response = await fetch( $server + '/api/event/' + id, {
      method: "delete",
			withCredentials: true
		});
    if ( ! response.ok) {
      notifier.warning('Event not found.');
    }
    goto('/');
	}

  const updateEvent = async () => {
    if (eventDate == null || eventTime == null) {
      notifier.danger('Event date or time missing');
    } else {
      var json = JSON.stringify({
        title: title,
        eventDate: eventDate,
        eventTime: eventTime,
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

<svelte:head>
	<title>Add</title>
</svelte:head>

<h1>Add Event</h1>

{#if $user && $user.anonymous != true}

<p> Enter your event information. The only field that is optional is the "Payment"
field, and if left empty will result in no information provided to the attendees
regarding how to pay, thus implying it is a free presentation.</p>

<div class=line>
<Textfield label="Title" lwidth="100px" vwidth="300px" bind:value={title} focused />
<p></p>
<div class=block>
  <div class=label>Date</div>
  <input id="eventDate" type="date" bind:value={eventDate}>
  {#if data}
    <i>was : {toDate(data.eventDate)}</i>
  {/if}
</div>
<div class=block>
  <div class=label>Time</div>
  <input id="eventDate" type="time" bind:value={eventTime}>
  {#if data}
    <i>was : {toTime(data.eventDate)} Zulu</i>
  {:else}
    <i>e.g. 10:25 AM</i>
  {/if}
</div>
<p></p>
<Textarea label="Description" vwidth="300px" vheight="100px" bind:value={description}/>
<p></p>
<Textfield label="Join" lwidth="100px" vwidth="300px" bind:value={join} />
<p></p>
<Textfield label="Payment" lwidth="100px" vwidth="300px" bind:value={payment} />
</div>

<div class=buttons>
{#if data}
<button type="button" on:click={updateEvent.bind()}>Update</button>
<button type="button" on:click={clearAll.bind()}>Clear</button>
&nbsp;&nbsp;
<button type="button" on:click={deleteEvent.bind()}>Delete</button>
{:else}
<button type="button" on:click={addEvent.bind()}>Add</button>
<button type="button" on:click={clearAll.bind()}>Clear</button>
{/if}
</div>
{:else}
<p> You are not logged in as an administrative user. Therefore, you are not
granted management rights. Contact dfrye@planez.co if you feel you are getting
this message in error. </p>
{/if}

<style>
.line {
  height: auto;
  padding-top: 10px;
}
.block {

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
</style>
