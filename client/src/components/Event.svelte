<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'
  import { convert, inTheFuture, toDate, toTime, toDateTime } from '../common.js'
  import { createEventDispatcher } from 'svelte';
  import { getSanitizingConverter } from 'pagedown';

  const dispatch = createEventDispatcher();
  var converter = getSanitizingConverter();

  export let event;
  export let header = false;

  onMount(function() {
  });

	// View the details of a given event
	const view = async (event) => {
		var text = event.target.innerText;
		select.set(text);
    goto("/view");
	}

  const showNote = async () => {
      dispatch('message', {
        action: 'showNote',
        id: event.eventId
      });
  }

</script>

{#if header}
  <div class=bag-fields>
    <div class="bag-id header">ID</div>
    <div class="bag-date header">Date</div>
    <div class="bag-presenter header">Presenter</div>
    <div class="bag-title header">Title</div>
  </div>
  <hr>
{:else}
  <div class=bag-fields>
    <div class="bag-id clickable" on:click={view.bind()}>{event.eventId}</div>
    {#if inTheFuture(event)}
      <div class="bag-date future">{toDateTime(event.eventDate)}</div>
    {:else}
      <div class="bag-date">{toDateTime(event.eventDate)}</div>
    {/if}
    <div class="bag-presenter">{event.presenter.name}</div>
    <div class="bag-title">
      {@html convert(event.title)}
      {#if event.notes}
        <div class="clickable finished_icon" on:click={showNote.bind()}>
          <img src="/icons8-realtime-16.png" alt="Note">
        </div>
      {/if}
    </div>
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

.finished_icon {
  margin-left: 10px;
  display: inline;
}

.bag-fields {
  display: flex;
  flex-wrap: wrap;
  width: 100%;
}

.bag-id {
  width: 8%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-date {
  width: 18%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.future {
  color: darkGreen;
}

.bag-presenter {
  width: 20%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
}

.bag-title {
  width: 54%;
  height: auto;
  padding-top: 5px;
  box-sizing: border-box;
  background-clip:content-box;
  text-align: top;
  display: inline;
}
</style>
