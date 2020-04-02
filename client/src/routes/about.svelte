<script>
import { onMount } from 'svelte';
import { server } from '../store.js'

let version = "N/A";

onMount(async () => {
	getVersion();
});

const getVersion = async () => {
	const response = await fetch( $server + '/api/version', {
		withCredentials: true
	});
	if (response.ok) {
		const json = await response.json();
		version = json.version;
	} else {
		version = "N/A";
	}
}

</script>

<svelte:head>
	<title>About</title>
</svelte:head>

<h1>About</h1>

<p> The WCFC Learning Center (version {version}) has been created to allow those
members of the WCFC community (primarily instructors) to communicate details of
online events they are hosting. This system was created in the wake of the 2019/2020
COVID-19 pandemic to support continuing training while flight operations at the
club have been shut down. </p>

<p> If you see an error (typo, wrong or incomplete answer, etc.) click on the
question ID number to send feedback. All constructive feedback is welcome. </p>

<p> This tool is built using the <i>Svelte</i> JavaScript framework. The
back-end is  built using the Java <i>DropWizard</i> restful server framework.
Both are delivered as a unit in a single <i>Docker</i> container. The database
is <i>MongoDB</i>, accessed from Java using the  <i>Morphia</i> library.</p>

<hr> <p><strong>If you have a question you've been asked, and don't see it here,
send it and the answer to <a href="mailto:dfrye@planez.co">dfrye@planez.co</a>
so it can be included in this question set!</strong></p>
