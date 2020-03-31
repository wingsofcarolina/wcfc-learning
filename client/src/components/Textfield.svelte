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
}
</style>
