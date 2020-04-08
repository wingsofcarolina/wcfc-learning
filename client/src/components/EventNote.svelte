<script>
  export let notes = '';
</script>

<div class=line>
  <div class=notes>{@html notes}</div>
</div>

<style>
.line {
  height: auto;
  margin: 10px;
}
.notes  {
    width: auto;
    height: auto;
    background: white;
    border: solid 1px black;
    border-radius: 2px;
    margin: 5px;
    padding: 15px;
    text-align: left;
    font-weight: normal;
}
</style>
