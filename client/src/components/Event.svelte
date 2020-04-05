<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'
  import { getSanitizingConverter } from 'pagedown';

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

  function toDate(ldt) {
		if (ldt) {
			return ldt[0] + '-' + zeroPad(ldt[1]) + "-" + zeroPad(ldt[2]);
		}
		return null;
	}
	function toTime(ldt) {
		if (ldt) {
			return zeroPad(ldt[3]) + ':' + zeroPad(ldt[4]);
		}
		return null;
	}
	function zeroPad(value) {
		if (value < 10)
			return '0' + value;
		else
			return value;
	}
	function toDateTime(ldt) {
		if (ldt) {
			return toDate(ldt) + "  " + toTime(ldt);
		} else {
			return null;
		}
	}

  function convert(rawText) {
    let rawMarkup = converter.makeHtml(rawText);
    return rawMarkup.replace(/^(?:<p>)?(.*?)(?:<\/p>)?$/, "$1")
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
    <div class=bag-date>{toDateTime(event.eventDate)}</div>
    <div class=bag-presenter>{event.presenter.name}</div>
    <div class=bag-title>
      {@html convert(event.title)}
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
}
</style>
