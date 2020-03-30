<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'
  import { getSanitizingConverter } from 'pagedown';

  let data = null;
  var converter = getSanitizingConverter();

  onMount(function() {
    report();
  });

  function manage(event) {
    var text = event.toElement.innerText;
    select.set(text);
    goto('/manage');
  }

  const report = async () => {
    var url;
    url = $server + '/api/report';
    const response = await fetch( url, {
      method: "post",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      }
    });
    if ( ! response.ok) {
      error = 'Generation of report failed';
    } else {
      data = await response.json();
    }
  }
</script>

<svelte:head>
	<title>Report</title>
</svelte:head>

<h1>Report</h1>

{#if data}
{#each data as question }
<li><span id="nav_button" on:click={manage.bind()}>{question.questionId}</span>
<span id=colon>:</span>
<span id=question>{question.question}</span><br>
{#if question.imageFile}
<span id=image><img src='/images/{question.imageFile}' alt='Missing {question.imageFile}' width='200'/></span><br>
{/if}
<span id=answer>{@html converter.makeHtml(question.answer)}</span>
</li>
{/each}
{/if}

<style>
#nav_button {
  text-decoration: none;
  color: blue;
  cursor: pointer;
}
#answer, #image {
  padding-left: 75px;
  display:inline-block;
}
</style>
