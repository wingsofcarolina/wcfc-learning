<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'

  export let id;
  export let date;
  export let owner;
  export let title;

  onMount(function() {
  });

	// View the details of a given event
	const view = async (owner) => {
		var text = event.toElement.innerText;
		select.set(text);
    goto("/view");
	}

  function toDateTime(ldt) {
    var formattedTime = ldt[1] + "/" + ldt[2] + "/" + ldt[0] + "  " +
                        ldt[3] + ':' + ldt[4];
    return formattedTime;
  }
</script>

<div class=box>
  <div class=label on:click={view.bind(owner)}>{id}</div>
  <div class=date>{toDateTime(date)}</div>
  <div class=owner>{owner.name}</div>
  <div class=title>{title}</div>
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
