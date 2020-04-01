<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'

  export let event;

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
</script>

<div class=box>
  <div class=label on:click={view.bind()}>{event.eventId}</div>
  <div class=date>{toDateTime(event.eventDate)}</div>
  <div class=owner>{event.owner.name}</div>
  <div class=title>{event.title}</div>
</div>

<style>
.box {
  position: relative;
  width: 700px;
  height: auto;
  background-color: #ffbf00;
}
.label    {
    float: left;
    text-align: left;
    color: #3968b3;
    width: 50px;
    cursor: pointer;
}
.date {
  width: 150px;
  float: left;
}
.owner {
  width: 150px;
  float: left;
}
.title  {
    background: #ffffff;
}
</style>
