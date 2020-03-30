<script>
  import { onMount, tick } from 'svelte';

  export let label;
  export let lwidth = "100px";
  export let vwidth = "200px";
  export let vheight = "100px";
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
    lab.style.width = lwidth;
    val.style.width = vwidth;
    val.style.height = vheight;
    if (focused) {
      focus();
    }
  });

</script>

<div class=line>
  <div class=label bind:this={lab}>{label}</div>
  <div class=value><textarea bind:value={value} bind:this={val}></textarea></div>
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
textarea { width: 100%; }
</style>
