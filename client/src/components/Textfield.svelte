<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'
  import { notifier } from '@beyonk/svelte-notifications'

  export let label;
  export let lwidth = "100px";
  export let vwidth = "200px";
  export let value;
  export let focused = false;
  export let password = false;
  export let readonly = false;
  export let help = null;

  let val;
  let lab;

  const focus = async () => {
    window.setTimeout(function ()
    {
      val.focus();
    }, 0);
  }

  onMount(function() {
    lab.style.width = lwidth;
    val.style.width = vwidth;
    if (focused) {
      focus();
    }
    if (password) {
      val.setAttribute('type', 'password');
    }
    if (readonly) {
      val.setAttribute('readonly', true);
    }
  });

</script>

<div class=line>
  <div class=label bind:this={lab}>{label}</div>
  <div class=value><input bind:value={value} bind:this={val}></div>
  {#if help}
    <div class="tooltip"><img alt=help src="/icons8-help-16.png">
      <span class="tooltiptext">{help}</span>
    </div>
  {/if}
</div>

<style>
.line {
}
.label    {
    float: left;
    text-align: left;
    right-margin: 10px;
}
.value  {
    background: #ffffff;
    display: inline-block;
}

/* Tooltip container */
.tooltip {
  position: relative;
  display: inline-block;
  /* border-bottom: 1px dotted black; /* If you want dots under the hoverable text */
  margin-left: 10px;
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
