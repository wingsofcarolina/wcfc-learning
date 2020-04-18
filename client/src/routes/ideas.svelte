<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { version, lastCheck, allowReload, requestReload, user, server, select, ideaId } from '../store.js'
  import Separator from '../components/Separator.svelte'
  import Idea from '../components/Idea.svelte'
  import DialogTextarea from '../components/DialogTextarea.svelte'

  let serverVersion = 'N/A';
	if ($allowReload == null) {
		allowReload.set(true);
	}

  let elm;
  let val;
  $: data = null;
  let description = "";
  let targetId = null;

  let update = null;
  let notes = null;

  onMount(function() {
    // Try to see if someone hit the reload button on the browser
    if ($server == null) {
      // Request a reload the application from the server!
      requestReload.set(true);
      goto('/');
    }

    checkVersion();
    getIdeas();
    focus();
  });

  const focus = async () => {
    if ($user && $user.anonymous != true && $user.validated == true) {
      window.setTimeout(function ()
      {
        val.focus();
      }, 0);
    }
  }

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

  const getIdea = async () => {
    var url;
    url = $server + '/api/idea/' + targetId;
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
      update = data.description;
      notes = data.notes;
      if (typeof notes === 'undefined') {
        notes = '';
      }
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

  const updateIdea = async () => {
    var json = JSON.stringify({
      description: update,
      notes: notes
    });

    const response = await fetch( $server + '/api/idea/update/' + targetId, {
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
      notifier.danger('Update of Idea failed');
    } else {
      var stuff = await response.json();
      notifier.success('Successfully updated Idea ' + stuff.ideaId);
      description = '';
      update = null;
      notes = null;
      getIdeas();
    }
  }

  const deleteIdea = async () => {
	  const response = await fetch( $server + '/api/idea/' + targetId, {
      method: "delete",
			withCredentials: true
		});
    if ( ! response.ok) {
      notifier.warning('Idea not deleted.');
    }
    getIdeas();
	}

  const voteForIdea = async () => {
	  const response = await fetch( $server + '/api/idea/vote/' + targetId, {
      method: "post",
			withCredentials: true
		});
    if ( ! response.ok) {
      notifier.warning('Vote not registered for idea.');
    }
    getIdeas();
	}

  function keypress(event) {
    if (event.code == 'Enter') {
      addIdea();
    }
  }

  // Dialog support (start)
	const convertButton = async () => {
    closeDialog();
    ideaId.set(targetId);
    select.set(null);
    goto("/edit");
	}

  const saveButton = async () => {
    closeDialog();
    updateIdea();
	}

  const deleteButton = async () => {
    closeDialog();
    deleteIdea();
	}

	function closeDialog() {
		var el = document.getElementById("modify_dialog");
		if (el) el.style.visibility = "hidden";
	}
  // Dialog support (end)

	function handleIdeaEvent(event) {
    let action = event.detail.action;
    targetId = event.detail.id;
    if (action == 'select') {
      getIdea();
  		var el = document.getElementById("modify_dialog");
  		if (el) el.style.visibility = "visible";
    } else if (action == 'vote') {
      voteForIdea();
    }
	}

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
	<title>Ideas</title>
</svelte:head>

<div class=heading1>
	<div class=heading_text>Ideas</div>
	<div class=refresh_button on:click={getIdeas.bind()}>
		<img alt=Refresh src=icons8-refresh-24.png>
	</div>
</div>

{#if $user && $user.anonymous != true && $user.validated == true}
<p> Enter a new idea to add to the idea "parking lot" page. To either create a new
    event from an existing idea, or to delete an idea, just click on the idea ID.
</p>

<div class=line>
  <div class=entry>
    <div class=label on:click={addIdea.bind()}>Add</div>
    <div class=value>
      <textarea cols="40" bind:value={description} bind:this={val} on:keypress={keypress.bind()}></textarea>
      <div class="tooltip"><img alt=help src="/icons8-help-16.png">
        <span class="tooltiptext">Enter a short title or description of your idea for a talk.</span>
      </div>
    </div>
  </div>
</div>
{/if}

{#if data}
<div class=ideas>
  <Idea header />
  {#each data as idea }
    <Idea on:message={handleIdeaEvent} idea={idea} />
  {/each}
</div>
{/if}

<div id="modify_dialog" class="dialog">
  <div>
    <p>Make changes to an idea, it's notes, convert it to an idea,
       or delete the idea?</p>
    <DialogTextarea label="Idea" bind:value={update} focused/>
    <DialogTextarea label="Notes" bind:value={notes}/>

    <button class=dialogButton on:click={closeDialog.bind()}>Cancel</button>
    &nbsp;&nbsp;
    <button class=dialogButton on:click={saveButton.bind()}>Save</button>
    <button class=dialogButton on:click={convertButton.bind()}>Convert</button>
    &nbsp;&nbsp;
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

<style>
.entry {
  height: 50px;
}
.value {
  display: inline-block;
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
.dialog-button {
  margin-left: 10px;
  margin-right: 10px;
}

/* Tooltip container */
.tooltip {
  position: relative;
  display: inline-block;
  /* border-bottom: 1px dotted black; /* If you want dots under the hoverable text */
  margin-left: 10px;
  vertical-align: top;
}

/* Tooltip text */
.tooltip .tooltiptext {
  visibility: hidden;
  width: 120px;
  background-color: #555;
  color: #fff;
  text-align: center;
  padding: 5px 0;
  border-radius: 6px;

  /* Position the tooltip text */
  position: absolute;
  z-index: 1;
  bottom: 125%;
  left: 50%;
  margin-left: -60px;

  /* Fade in tooltip */
  opacity: 0;
  transition: opacity 0.3s;
}

/* Tooltip arrow */
.tooltip .tooltiptext::after {
  content: "";
  position: absolute;
  top: 100%;
  left: 50%;
  margin-left: -5px;
  border-width: 5px;
  border-style: solid;
  border-color: #555 transparent transparent transparent;
}

/* Show the tooltip text when you mouse over the tooltip container */
.tooltip:hover .tooltiptext {
  visibility: visible;
  opacity: 1;
}
</style>
