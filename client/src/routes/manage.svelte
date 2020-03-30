<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { user, server, select } from '../store.js'
  import { notifier } from '@beyonk/svelte-notifications'
  import Textfield from '../components/Textfield.svelte'
  import Editarea from '../components/Editarea.svelte'

  let elm;
  let val;
  let id = null;
  let question = "";
  let answer = "";
  let data = null;
  let files = "";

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
    if ($select != null) {
      id = $select;
      getQuestion();
    }
    focus();
  });

  function setFileInput(ctrl, value) {
    try {
      ctrl.value = value;
    } catch(ex) { }
  }

  function clearFileInput(ctrl) {
    if (ctrl != null) {
      try {
        ctrl.value = null;
      } catch(ex) { }
      if (ctrl.value) {
        ctrl.parentNode.replaceChild(ctrl.cloneNode(true), ctrl);
      }
    }
  }

  function clear() {
    data = null;
    id = null;
    question = '';
    answer = '';
    clearFileInput(document.getElementById("imageFile"));
    focus();
  }

  function clearAll() {
    clear();
    select.set(null);
  }

  const getQuestion = async () => {
	  const response = await fetch( $server + '/api/question/private/' + id, {
			withCredentials: true
		});
    if (response.ok) {
      data = await response.json();
      id = data.questionId;
      question = data.question;
      answer = data.answer;
    } else {
      notifier.warning('Question not found.');
      var save = id;
      clear();
      id = save;
    }
	}

  const deleteQuestion = async () => {
	  const response = await fetch( $server + '/api/question/private/' + id, {
      method: "delete",
			withCredentials: true
		});
    if ( ! response.ok) {
      notifier.warning('Question not found.');
    }
    clear();
	}

  const addQuestion = async () => {
    var json = JSON.stringify({
      question: question,
      answer: answer
    });
    let formData = new FormData();
    if (files.length > 0) {
      formData.append("photo", files[0]);
      formData.append("filename", files[0].name);
    }
    formData.append("json", json);

    const response = await fetch( '/api/add', {
      method: "post",
      withCredentials: true,
      headers: {
        'Accept': 'application/json',
      },
      //make sure to serialize your JSON body
      body: formData
    });
    if ( ! response.ok) {
      notifier.warning('Add of question failed');
    } else {
      var stuff = await response.json();
      notifier.success('Successfully added question ' + stuff.questionId);
      // Clear the data for the next entry
      clearAll();
    }
  }

  const updateQuestion = async () => {
    var json = JSON.stringify({
      question: question,
      answer: answer
    });

    const response = await fetch( '/api/update/' + id, {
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
      notifier.warning('Update of question failed');
    } else {
      // Clear the data for the next entry
      clearAll();
    }
  }

  const viewQuestion = async () => {
    if (id) {
      select.set(id);
      goto('/');
    }
  }

  const htmlReport = async () => {
    goto('/report');
  }

  function keypress(event) {
    if (event.code == 'Enter') {
      getQuestion();
    }
  }
</script>

<svelte:head>
	<title>Manage</title>
</svelte:head>

<h1>Manage</h1>

{#if $user && $user.anonymous != true}

<p> Enter a question ID in the "Fetch" field to retrieve an existing question to
edit. Simply enter a new question/answer pair (with an empty ID field) to create
a new question in the database.</p>

<div class=line>
  <div class="label left" on:click={getQuestion.bind()}>Fetch</div>
  <div class=value>
    <input bind:value={id} bind:this={val} on:keypress={keypress.bind()}>
    <div class="label right" on:click={viewQuestion.bind()}>View</div>
  </div>
</div>
<p></p>
<div class=input>
  <Editarea label="Question" width=100px bind:value={question}/>
  <p></p>
  {#if data}
    {#if data.imageFile != null}
      Associated images can't be altered when editing/updating a question.
    {/if}
  {:else}
  <input id="imageFile" type="file" bind:files>
  {/if}
  <p></p>
  <Editarea label="Answer" width=100px bind:value={answer} preview />
</div>

{#if data}
<button type="button" on:click={updateQuestion.bind()}>Update</button>
<button type="button" on:click={clearAll.bind()}>Clear</button>
&nbsp;
<button type="button" on:click={deleteQuestion.bind()}>Delete</button>
{:else}
<button type="button" on:click={addQuestion.bind()}>Add</button>
<button type="button" on:click={clearAll.bind()}>Clear</button>
{/if}
<p></p>
<hr>
<p></p>
<p>Click the following button to get a complete listing of the questions :</p>
<button type="button" on:click={htmlReport.bind()}>HTML Report</button>
{:else}
<p> You are not logged in as an administrative user. Therefore, you are not
granted management rights. Contact dfrye@planez.co if you feel you are getting
this message in error. </p>
{/if}

<style>
.line {
  height: auto;
  padding-top: 10px;
}
.label {
  text-align: left;
  padding-left: 10px;
  padding-right: 10px;
  margin-right: 10px;
  cursor: pointer;
  border-radius: 2px;
  border: 1px solid #888888;
}
.left {
  float: left;
}
.right {
  float: right;
}
.input {
  margin-top: 10px;
}
</style>
