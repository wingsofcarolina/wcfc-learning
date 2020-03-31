<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'

  export let idea;

  onMount(function() {
  });
</script>

<div class=bag-fields>
  <div class=bag-label>{idea.ideaId}</div>
  <div class=bag-owner>{idea.owner.name}</div>
  <div class=bag-desc>{idea.description}</div>
</div>

<style>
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

.bag-owner {
  width: 15%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-desc {
  width: 75%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}
</style>
