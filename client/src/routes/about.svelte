<script>
import { version } from '../store.js'

</script>

<svelte:head>
	<title>About</title>
</svelte:head>

<h1>About</h1>

<p> The WCFC Learning Center (version {$version}) has been created to allow those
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

Some icons have been provided by Icon8. They include the following icons :

<ul>
<li><a target="_blank" href="https://icons8.com/icons/set/note">Note icon</a>
		icon by <a target="_blank" href="https://icons8.com">Icons8</a>
</ul>

<hr> <p><strong>If you have a question you've been asked, and don't see it here,
send it and the answer to <a href="mailto:dfrye@planez.co">dfrye@planez.co</a>
so it can be included in this question set!</strong></p>
