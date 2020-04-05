<script>
  import { onMount } from 'svelte';
  import { goto } from '@sapper/app';
  import { notifier } from '@beyonk/svelte-notifications'
  import { user, server, select, ideaId } from '../store.js'
  import Textfield from '../components/Textfield.svelte'
  import Textarea from '../components/Textarea.svelte'

  let val;
  let subject = null;
  let message = "";

  function clearAll() {
    subject = null;
    message = "";
  }

  onMount(function() {
  });

  const sendBroadcast = async () => {
    var json = JSON.stringify({
      subject: subject,
      message: message
    });

    const response = await fetch( '/api/broadcast', {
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
      notifier.warning('Broadcast to users failed');
    } else {
      goto('/');
    }
  }

  function keypress(event) {
    if (event.code == 'Enter') {
      sendBroadcast();
    }
  }
</script>

<svelte:head>
	<title>Broadcast</title>
</svelte:head>

<h1>Broadcast to Users</h1>

{#if $user && $user.anonymous != true}
<p> This will send a broadcast email to all registered users of the WCFC
    Learning Center. While this is a relatively small number of people, do
    be prudent in using this capability as nobody likes gratuitous spam.
</p>
<div class=presentation>
  <Textfield label="Subject" lwidth="100px" vwidth="300px" bind:value={subject} focused />
  <p>&nbsp;</p>
  <Textarea label="Message" vwidth="500px" vheight="100px" bind:value={message}/>
</div>

<div class=buttons>
  <button type="button" on:click={sendBroadcast.bind()}>Send</button>
  <button type="button" on:click={clearAll.bind()}>Clear</button>
</div>
{:else}
<p> This capability is only available to administrative users! What the heck
    are you doing here? Please email <a href=mailto:dfrye@planez.co>Dwight Frye</a>
    and let him know about this weirdness. That way he can fix it. He promises
    to not be mad (at you, at least).</p>
{/if}
<style>
.presentation {
  height: auto;
  padding-top: 10px;
}
.block {

}
.label    {
    float: left;
    text-align: left;
    right-margin: 10px;
    width: 100px;
}
.buttons {
  margin-top: 20px;
  margin-left: 100px;
}
</style>
