<script>
  import { onMount, tick } from 'svelte';
  import { getSanitizingConverter } from 'pagedown';

  export let label;
  export let width;
  export let value;
  export let focused = false;
  export let preview = false;
  var converter = getSanitizingConverter();
  let formatted = '';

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

  // This weird constructino will execute the desired code
  // after the comma upon any change to the referenced
  // property. Wacky, but there you have it.
  $: value, formatted = converter.makeHtml(value);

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
.preview {
  height: auto;
  min-height: 100px;
  border: 1px solid blue;
}
textarea { width: 100%; height: 100px; }
</style>

<div class=line>
  <div class=label bind:this={lab}>{label}</div>
  <div class=value><textarea bind:value={value} bind:this={val}></textarea></div>
  {#if preview}
  <div class=preview>{@html formatted}</div>
  {/if}
</div>
