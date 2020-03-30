<script>
  import { onMount } from 'svelte';

  export let label;
  export let width;
  export let value;
  export let focused = false;
  export let password = false;

  let val;
  let lab;

  const focus = async () => {
    window.setTimeout(function ()
    {
      val.focus();
    }, 0);
  }

  onMount(function() {
    lab.style.width = width;
    if (focused) {
      focus();
    }
    if (password) {
      val.setAttribute("type", "password");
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
</style>
<div class=line>
  <div class=label bind:this={lab}>{label}</div>
  <div class=value><input bind:value={value} bind:this={val}></div>
</div>
