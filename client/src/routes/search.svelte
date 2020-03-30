<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select } from '../store.js'

  let elm;
  let val;
  let value = "";
  let data = null;
  let questions = true;
  let answers = false;

  const focus = async () => {
    window.setTimeout(function ()
    {
      val.focus();
    }, 0);
  }

  const getUser = async () => {
	  const response = await fetch( $server + '/api/user/current', {
			withCredentials: true
		});
		if (response.ok) {
		  const json = await response.json();
			user.set(json);
		} else {
      user.set(null);
    }
	}

  onMount(function() {
    getUser();
    select.set(null);
    focus();
  });

  function clear() {
    data = null;
    value = '';

    focus();
  }

  function clearAll() {
    clear();
  }

  const searchQuestions = async () => {
    var json = JSON.stringify({
      search: value,
      searchQuestions: questions,
      searchAnswers: answers
    });

    var url = $server + '/api/search';
    const response = await fetch( url, {
      method: "post",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json'
      },
      //make sure to serialize your JSON body
      body: json
    });
    if ( ! response.ok) {
      notifier.warning('No entries match request.');
    } else {
      data = await response.json();
    }
	}

  function handle(event) {
    var text = event.toElement.innerText;
    select.set(text);
    if ($user && $user.anonymous != true) {
      goto('/manage');
    } else {
      goto('/');
    }
  }

  function keypress(event) {
    if (event.code == 'Enter') {
      searchQuestions();
    }
  }
</script>

<svelte:head>
	<title>Search</title>
</svelte:head>

<h1>Search</h1>

<p> Enter text to search for in the "Search" field to retrieve a list of candidate
questions. </p>

<div class=line>
  <div class=query>
    <div class=label on:click={searchQuestions.bind()}>Search</div>
    <div class=value><input bind:value={value} bind:this={val} on:keypress={keypress.bind()}></div>
  </div>
  <div class=scope>
    <input type='checkbox' bind:checked={questions}>Search Questions<br>
    <input type='checkbox' bind:checked={answers} >Search Answers<br>
  </div>
</div>
<p></p>
{#if data}
<ul>
{#each data as question }
<li><span id="nav_button" on:click={handle.bind()}>{question.questionId}</span>
<span id=colon>:</span>
<span id=question>{question.question}</span>
{/each}
</ul>
{/if}

<style>
.query {
  height: 50px;
}
.line {
  height: auto;
  padding-top: 10px;
  padding-bottom: 10px;
}
.label    {
  float: left;
  text-align: left;
  padding-left: 10px;
  padding-right: 10px;
  margin-right: 10px;
  cursor: pointer;
  border-radius: 2px;
  border: 1px solid #888888;
}
.value  {
}
#nav_button {
  text-decoration: none;
  cursor: pointer;
}
#colon {
  text-decoration: none;
  padding: 0.25em;
  text-align: center;
}
</style>
