<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select, ideaId } from '../store.js'
  import { createEventDispatcher } from 'svelte';

	const dispatch = createEventDispatcher();

  export let idea;
  export let header = false;

  onMount(function() {
  });

  function sayHello(message) {
    dispatch('message', {
      id: idea.ideaId
    });
  }
</script>

{#if header}
<div class=bag-fields>
    <div class="bag-label header">ID</div>
    <div class="bag-author header">Author</div>
    <div class="bag-desc header">Title</div>
  </div>
  <hr>
{:else}
  <div class=bag-fields>
    {#if $user && $user.anonymous != true}
      <div class="bag-label clickable" on:click={sayHello.bind()}>{idea.ideaId}</div>
    {:else}
      <div class="bag-label">{idea.ideaId}</div>
    {/if}
    <div class=bag-author>{idea.author.name}</div>
    <div class=bag-desc>{idea.description}</div>
  </div>
{/if}

<style>
.header {
  font-weight: bold;
}

.clickable {
  color: #3968b3;
  cursor: pointer;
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

.bag-author {
  width: 20%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-desc {
  width: 70%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}
</style>
