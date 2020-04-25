<script>
	import { onMount } from 'svelte';
	import { goto } from '@sapper/app';
	import { version, server, requestReload } from '../store.js'

	onMount(function() {
		// See if someone hit the reload button on the browser
		if ($server == null) {
			// Request a reload the application from the server!
			requestReload.set(true);
			goto('/');
		}
	});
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

<h2>Cookies</h2>

<p> This site uses two cookies, and one piece of local storage. One cookie is a
simple tracking cookie used to indicate that the browser has touched the site at
least once in the past. Another cookie is used to store a cryptographically
secure login token identifying the user to the site. The one local storage item
indicates whether the user has seen the cookie usage banner as is now required
by the <a target='_blank' href='https://www.cookielaw.org/the-cookie-law/'>
European Union</a>. </p>

<p> <b>NOTE</b> : By continuing to use this site you implicitly agree to the use
of this storage  on your device. </p>

<h2>Technology</h2>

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
<li><a target="_blank" href="https://icons8.com/icons/set/refresh">Refresh icon</a>
		icon by <a target="_blank" href="https://icons8.com">Icons8</a>
</ul>

<hr> <p><strong>If you have problems with the system, or suggestions for new
functionality send mail to <a href="mailto:dfrye@planez.co">dfrye@planez.co</a>
so your input can be considered.</strong></p>

<hr>
<h2>Change Log</h2>

<h3>Changes in 2.0.3</h3>
<ul>
<li>Add cookie warning to the home page/li>
</ul>

<h3>Changes in 2.0.2</h3>
<ul>
<li>Reverse the order of past events, newest first</li>
<li>Clear fields when clicking on add event from the view page</li>
</ul>

<h3>Changes in 2.0.1</h3>
<ul>
<li>Remove HTML escaping, as it is causing grief</li>
<li>Add email to admins upon registration of new user</li>
</ul>

<h3>Changes in 2.0</h3>
<ul>
<li>Make Google Calendar updates asynchronous to stop blocking UI</li>
<li>Make singletons for the mailer utility, calendar, and calendar service objects</li>
<li>Add retries to add/update in Google calendar integration</li>
<li>With the major change to making the service multi-threaded, bumping the version to 2.0</li>
</ul>

<h3>Changes in 1.2.9</h3>
<ul>
<li>WCFC Google Calendar integration</li>
</ul>

<h3>Changes in 1.2.8</h3>
<ul>
<li>This is a database migration only change, adding UUID to events</li>
</ul>

<h3>Changes in 1.2.7</h3>
<ul>
<li>Change how user and presenter are compared</li>
<li>Further block unvalidated users</li>
<li>Send an email when unvalidated users are cleaned</li>
</ul>

<h3>Changes in 1.2.6</h3>
<ul>
<li>Improve spacing on home/index page when no events scheduled</li>
<li>Modify the approve/decline registration process</li>
<li>Remove extra &lt;style&gt; section from template, fixing bad CSS</li>
</ul>

<h3>Changes in 1.2.5</h3>
<ul>
<li>Removed the someone-voted Slack notifications</li>
<li>Changed some language on the home/index page</li>
<li>Changed some language in the border section of the page</li>
<li>Perform app version check on Ideas page, and offer to reload</li>
<li>Catch the browser reload button and do-the-right-thing</li>
</ul>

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
