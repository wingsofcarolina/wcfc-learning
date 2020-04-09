<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select, requestReload } from '../store.js'
  import Event from '../components/Event.svelte'

  let elm;
  let val;
  let value = "";
  let data = null;
  let titles = true;
  let descriptions = false;

  onMount(function() {
    // See if someone hit the reload button on the browser
    if ($server == null) {
      // Request a reload the application from the server!
      requestReload.set(true);
      goto('/');
    }

    getUser();
    select.set(null);
    focus();
  });

  const focus = async () => {
    window.setTimeout(function ()
    {
      val.focus();
    }, 0);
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

  const searchEvents = async () => {
    var json = JSON.stringify({
      search: value,
      searchTitles: titles,
      searchDescriptions: descriptions
    });

    var url = $server + '/api/event/search';
    const response = await fetch( url, {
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
      notifier.warning('No entries match request.');
    } else {
      data = await response.json();
    }
	}

  function keypress(event) {
    if (event.code == 'Enter') {
      searchEvents();
    }
  }
</script>

<svelte:head>
	<title>Search</title>
</svelte:head>

<h1>Search</h1>

<p> Enter text to search for in the "Search" field to retrieve a list of candidate
events. </p>

<div class=line>
  <div class=query>
    <div class=label on:click={searchEvents.bind()}>Search</div>
    <div class=value><input bind:value={value} bind:this={val} on:keypress={keypress.bind()}></div>
  </div>
  <div class=scope>
    <input type='checkbox' bind:checked={titles}>Search Titles<br>
    <input type='checkbox' bind:checked={descriptions} >Search Descriptions<br>
  </div>
</div>
<p></p>
{#if data}
<div class=events>
  {#each data as event }
    <Event event={event} />
  {/each}
</div>
{/if}

<style>
.query {
  height: 50px;
}
.line {
  height: auto;
  padding-top: 10px;
  padding-bottom: 10px;
}
.label    {
  float: left;
  text-align: left;
  padding-left: 10px;
  padding-right: 10px;
  margin-right: 10px;
  cursor: pointer;
  border-radius: 2px;
  border: 1px solid #888888;
}
</style>
