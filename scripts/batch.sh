#!/bin/bash

do_add()
{
  if [ -z "$1" ] && [ -z "$2" ]; then
    echo "Missing one or more argument. Skipping."
  else
    curl -d "[ {\"question\":\"${1}\", \"answer\":\"${2}\"} ]" -H "Content-Type: application/json" -X POST http://oral.planez.co/api/add
  fi
}

do_add "What must be present in order for a thunderstorm to form?" "Unstable atmosphere, substantial moisture, and lifting action."
do_add "What are the stages of a thunderstorm?" "Cumulus, mature, and dissipating."
do_add "What is wind shear? Why is it an operational hazard?" "Rapid change in wind direction or velocity – it can cause dramatic changes in indicated airspeed and cause turbulence within the shear zone."
do_add "What does dew point mean?" "The temperature where the air becomes saturated."
do_add "Discuss the types of fog. Advection, Radiation, Upslope, Precipitation-Induced" "<ul><li>Advection : moist warm air moves over colder land or water<li>Radiation: forms on clear nights with little or no wind and only over land<li>Upslope: moist unstable air is cooled as wind pushes it up a slope<li>Precipitation Induced: warm rain falls through cool air. Evaporation from the rain saturates the cool air and fog forms.</ul>"
do_add "What types of weather briefings can you get from a Flight Service Station briefer?" "Standard, Abbreviated, and Outlook.</br>(AIM 7-1-4)"
do_add "What is a METAR? Types, issue, and valid times?" "A METAR is an Aviation Routine Weather Report. It is issued hourly (special METARS can issued intermittently when important changes to the previously issued report occur) and are valid for the hour.</br> (AIM 7-1-31)"
do_add "What is a TAF? Issue, valid times, area of coverage?" "A TAF is a Terminal Aerodrome Forecast. It is issued 4 times a day, every 6 hours. They are valid for 24-30 hours. The forecast is for an area within 5sm of airport.</br>(AIM 7-1-31)"
