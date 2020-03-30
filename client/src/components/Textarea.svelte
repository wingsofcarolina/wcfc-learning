<script>
  import { onMount, tick } from 'svelte';

  export let label;
  export let width;
  export let value;
  export let focused = false;

  let val;
  let lab;

  const focus = async () => {
    window.setTimeout(function ()
    {
      val.focus();
    }, 0);
    await tick();
  }

  onMount(function() {
    lab.style.width = width;
    if (focused) {
      focus();
    }
  });

</script>
<style>
.line {
}
.label    {
    float: left;
    text-align: left;
}
.value  {
    background: #ffffff;
}
textarea { width: 100%; height: 100px; }
</style>

<div class=line>
  <div class=label bind:this={lab}>{label}</div>
  <div class=value><textarea bind:value={value} bind:this={val}></textarea></div>
</div>
