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
<li><a target="_blank" href="https://icons8.com/icons/set/help">Help icon</a>
		icon by <a target="_blank" href="https://icons8.com">Icons8</a>
<li><a target="_blank" href="https://icons8.com/icons/set/realtime-protection">Realtime icon</a>
		icon by <a target="_blank" href="https://icons8.com">Icons8</a>
</ul>

<hr> <p><strong>If you have problems with the system, or suggestions for new
functionality send mail to <a href="mailto:dfrye@planez.co">dfrye@planez.co</a>
so your input can be considered.</strong></p>

<hr>
<h2>Change Log</h2>

<h3>Changes in 1.2.4</h3>
<ul>
<li>Rework how events are displayed (upcoming versus past)</li>
<li>Fix a CSS error that crept in during v1.2.3</li>
<li>Fix a typos on the About page</li>
</ul>

<h3>Changes in 1.2.3</h3>
<ul>
<li>Fix an "off by one" error in a date conversion</li>
</ul>
<h3>Changes in 1.2.2</h3>
<ul>
<li>Tooltip context help has been added to some fields</li>
<li>The ability to add a note to an event that has passed</li>
<li>Highlighting still-to-happen versus already-happened events</li>
<li>Make it possible for users to see notes about passed events</li>
<li>Change the order of events so that the events in the future are on top</li>
</ul>

<h3>Changes in 1.2.1</h3>
<ul>
<li>Add pointer cursor to thumbs-up icon</li>
<li>Change the note indicator on Ideas from a ** to a note icon</li>
</ul>
