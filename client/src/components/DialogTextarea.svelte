<script>
  import { onMount, tick } from 'svelte';

  export let label;
  export let value = '';
  export let rows = 5;
  export let focused = false;

  let val;

  onMount(function() {
    if (focused) {
      focus();
    }
  });

  const focus = async () => {
    window.setTimeout(function ()
    {
      val.focus();
    }, 0);
    await tick();
  }
</script>

<div class=line>
  <div class=label>{label}</div>
  <div class=value><textarea rows={rows} bind:value={value} bind:this={val}></textarea></div>
</div>

<style>
.line {
  height: auto;
}
.label    {
    float: left;
    text-align: left;
    right-margin: 10px;
    width: 50px;
    height: auto;
    display: inline;
}
.value  {
    background: #ffffff;
    width: 300px;
    display: inline;
    height: auto;
}
textarea { width: 100%; }
</style>
