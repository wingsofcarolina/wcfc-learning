<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'
  import { notifier } from '@beyonk/svelte-notifications'
  import TimePicker  from "svelte-touch-timepicker";
  import Datepicker from '../components/Datepicker.svelte'
  import Textfield from '../components/Textfield.svelte'
  import Textarea from '../components/Textarea.svelte'

  var options =  { year: 'numeric', month: '2-digit', day: '2-digit' };

  let elm;
  let val;
  let id = null;
  let date = null;
  let data = null;
  let formattedSelected = new Date().toLocaleDateString("en-US", options);
  let time = new Date();
  $: _time = time.toLocaleTimeString("en-US");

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

  onMount(function() {
    getUser();
    if ($select != null) {
      id = $select;
      getEvent();
    }
    focus();
    time.style = "text-align: center;";
  });

  function clear() {
    data = null;
    id = null;
    Event = '';
    answer = '';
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
      description: description,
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
      notifier.success('Successfully added Event ' + stuff.EventId);
      // Clear the data for the next entry
      clearAll();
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
    clear();
	}

  const updateEvent = async () => {
    var json = JSON.stringify({
      Event: Event,
      answer: answer
    });

    const response = await fetch( '/api/update/' + id, {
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
      // Clear the data for the next entry
      clearAll();
    }
  }

  const viewEvent = async () => {
    if (id) {
      select.set(id);
      goto('/');
    }
  }
</script>

<svelte:head>
	<title>Add</title>
</svelte:head>

<h1>Add</h1>

{#if $user && $user.anonymous != true}

<p> Enter your event information. The only field that is optional is the "Payment"
field, and if left empty will result in no information provided to the attendees
regarding how to pay, thus implying it is a free presentation.</p>

<div class=line>
<Textfield label="Title" lwidth="100px" vwidth="300px" focused />
<p></p>
<div class=block>
<div class=label>Date</div>
  <Datepicker bind:formattedSelected>
    <button class='date-button'>
      {formattedSelected}
    </button>
  </Datepicker>
</div>
<div class=block>
  <div class=label>Time</div>
  <TimePicker classes="center-text" bind:time />
</div>
<p></p>
<Textarea label="Description" vwidth="300px" vheight="100px"/>
<Textfield label="Payment" lwidth="100px" vwidth="300px" focused />
</div>

{#if data}
<button type="button" on:click={updateEvent.bind()}>Update</button>
<button type="button" on:click={clearAll.bind()}>Clear</button>
{:else}
<button type="button" on:click={addEvent.bind()}>Add</button>
<button type="button" on:click={clearAll.bind()}>Clear</button>
{/if}
{:else}
<p> You are not logged in as an administrative user. Therefore, you are not
granted management rights. Contact dfrye@planez.co if you feel you are getting
this message in error. </p>
{/if}

<style>
:root{
  --svtt-popup-bg-color: white;
  --svtt-popup-color: black;
  --svtt-popup-radius: 4px;
  --svtt-font-size: 20px;
  --svtt-button-color: black;
  --svtt-button-bg-color: transparent;
  --svtt-border: 1px solid grey;
  --svtt-button-box-shadow: none;
  --svtt-bar-color: grey;
}
.line {
  height: auto;
  padding-top: 10px;
}
.block {

}
.center {
  text-align: center;
}
.label    {
    float: left;
    text-align: left;
    right-margin: 10px;
    width: 100px;
}
.date-button    {
  float: left;
  text-align: center;
  cursor: pointer;
  border: 1px solid #888888;
  width: 180px;
  height: 24px;
  background: #ffffff;
}
</style>
