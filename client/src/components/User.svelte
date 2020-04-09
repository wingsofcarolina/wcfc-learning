<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select, ideaId } from '../store.js'
  import { createEventDispatcher } from 'svelte';

	const dispatch = createEventDispatcher();

  export let entity;
  export let header = false;

  onMount(function() {
  });

  function doResetPassword(message) {
    dispatch('message', {
      action: 'resetPassword',
      email: entity.email
    });
  }

  function doApprove(message) {
    dispatch('message', {
      action: 'approve',
      id: entity.userId
    });
  }
  function doDeny(message) {
    dispatch('message', {
      action: 'deny',
      id: entity.userId
    });
  }

  function toDate(timestamp) {
    let date = new Date(timestamp);
    var dd = date.getDate();
    var mm = date.getMonth()+1;
    var yyyy = date.getFullYear();
    if (dd < 10) dd = '0' + dd;
    if (mm < 10) mm = '0'+mm;
    return yyyy+'-'+mm+'-'+dd;
  }
</script>

{#if header}
  <div class=bag-fields>
    <div class="bag-email header">Email</div>
    <div class="bag-name header">Name</div>
    <div class="bag-email header">Created</div>
    <div class="bag-admin header">Admin</div>
  </div>
  <hr>
{:else}
  <div class=bag-fields>
    <div class="bag-email clickable" on:click={doResetPassword.bind()}>{entity.email}</div>
    <div class=bag-name>{entity.name}</div>
    {#if entity.validated}
      <div class=bag-created>{toDate(entity.created)}</div>
    {:else}
      <div class="bag-created">
        <div class="clickable approve" on:click={doApprove.bind()}>Approve</div>
        &nbsp;/&nbsp;
        <div class="clickable approve" on:click={doDeny.bind()}>Deny</div>
      </div>
    {/if}
    <div class=bag-admin>{entity.admin}</div>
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

.bag-created {
  width: 30%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-name {
  width: 30%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-email {
  width: 30%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-admin {
  width: 10%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.approve {
  color: #c21929;
  display:inline;
}
</style>
