<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select } from '../store.js'
  import Separator from '../components/Separator.svelte'
  import Idea from '../components/Idea.svelte'

  let elm;
  let val;
  let data = null;
  let description = "";

  const focus = async () => {
    window.setTimeout(function ()
    {
      val.focus();
    }, 0);
  }

  onMount(function() {
    getIdeas();
    focus();
  });

  const getIdeas = async () => {
    var url;
    url = $server + '/api/idea/all';
    const response = await fetch( url, {
      method: "get",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    });
    if ( ! response.ok) {
      notifier.warning('Generation of idea list failed');
    } else {
      data = await response.json();
    }
  }

  const addIdea = async () => {
    var json = JSON.stringify({
      description: description
    });

    const response = await fetch( $server + '/api/idea/add', {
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
      notifier.danger('Add of Idea failed');
    } else {
      var stuff = await response.json();
      notifier.success('Successfully added Idea ' + stuff.ideaId);
      description = '';
      getIdeas();
    }
  }

  function keypress(event) {
    if (event.code == 'Enter') {
      addIdea();
    }
  }
</script>

<svelte:head>
	<title>Ideas</title>
</svelte:head>

<h1>Ideas</h1>

<p> Enter a new idea to add to the idea "parking lot" page.  </p>

{#if $user && $user.anonymous != true}
<div class=line>
  <div class=entry>
    <div class=label on:click={addIdea.bind()}>Add</div>
    <div class=value>
      <textarea cols="40" bind:value={description} bind:this={val} on:keypress={keypress.bind()}></textarea>
    </div>
  </div>
</div>
{/if}

{#if data}
<div class=ideas>
  {#each data as idea }
    <Idea idea={idea} />
  {/each}
</div>
{/if}

<style>
.entry {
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
