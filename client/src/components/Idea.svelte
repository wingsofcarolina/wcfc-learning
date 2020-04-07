<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select, ideaId } from '../store.js'
  import { createEventDispatcher } from 'svelte';
  import { getSanitizingConverter } from 'pagedown';

	const dispatch = createEventDispatcher();
  var converter = getSanitizingConverter();

  export let idea;
  export let header = false;

  onMount(function() {
  });

  function doClick(message) {
    dispatch('message', {
      action: 'select',
      id: idea.ideaId
    });
  }

  const doVote = async () => {
      dispatch('message', {
        action: 'vote',
        id: idea.ideaId
      });
  }

  function convert(rawText) {
    let rawMarkup = converter.makeHtml(rawText);
    return rawMarkup.replace(/^(?:<p>)?(.*?)(?:<\/p>)?$/, "$1")
  }
</script>

{#if header}
<div class=bag-fields>
    <div class="bag-label header">ID</div>
    <div class="bag-vote header">Votes</div>
    <div class="bag-author header">Author</div>
    <div class="bag-desc header">Title</div>
  </div>
  <hr>
{:else}
  <div class=bag-fields>
    {#if $user && $user.anonymous != true}
      <div class="bag-label clickable" on:click={doClick.bind()}>{idea.ideaId}</div>
    {:else}
      <div class="bag-label">{idea.ideaId}</div>
    {/if}
    <div class=bag-vote bag-vote-thumb>
      <div class=thumb-image>
        <img src="/thumbsup.png" alt=vote on:click={doVote.bind()}>
      </div>
      {#if idea.upvotes}
        <div class=thumb-count>{idea.upvotes}</div>
      {/if}
    </div>
    <div class=bag-author>{idea.author.name}</div>
    <div class=bag-desc>
      {@html convert(idea.description)}
      {#if idea.notes}
        &nbsp;&nbsp;
        {#if $user && $user.anonymous != true}
          <div class="clickable note_icon" on:click={doClick.bind()}>
            <img src="/icons8-note-16.png" alt="Note">
          </div>
        {/if}
      {/if}
    </div>
  </div>
{/if}

<style>
.header {
  font-weight: bold;
}

.thumb-image {
  position: absolute;
  margin-left: 20px;
  cursor: pointer;
}
.thumb-count {
  position: absolute;
  color: #c21929;
  transform: translate(-50%, 0%);
}

.clickable {
  color: #3968b3;
  cursor: pointer;
}

.note_icon {
  display: inline;
}

.bag-fields {
  display: flex;
  flex-wrap: wrap;
  width: 100%;
}

.bag-label {
  width: 10%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-vote {
  width: 10%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-author {
  width: 20%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-desc {
  width: 60%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}
</style>
