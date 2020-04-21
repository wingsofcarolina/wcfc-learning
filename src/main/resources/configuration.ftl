######

# Location of the MongoDB server
# If on a Docker network, just give the name of the MongoDB
# container. Otherwise give the IP:PORT for the MongoDB process.
mongodb: ${MONGODB!'mongodb'}

# Operational mode, DEV or PROD
mode: ${MODE!'PROD'}

# Decide if we want to sync or not
calendarSync: ${SYNC!'true'}

# Calendar ID, if sync is enabled (default is WCFC calendar)
calendarId: ${CALENDARID!'n2u15pg1160f7ro6ucuabo2ntc@group.calendar.google.com'}

# Token Path
tokens: ${TOKENS!"/data/tokens"}

# Slack target channel (default is Planez #notify channel)
slackTarget: ${SLACK!'REDACTED'}

# Configure ports used by DropWizard
server:
    type: simple
    connector:
        type: http
        port: ${SERVER_PORT!'9322'}
    applicationContextPath: /
    adminContextPath: /admin
    requestLog:
        appenders:
          - type: file
            currentLogFilename: log/wcfc-learning-http.log
            threshold: ALL
            archive: true
            archivedLogFilenamePattern: log/wcfc-learning-%i-%d-http.log
            maxFileSize: 500MB
            archivedFileCount: 5
            timeZone: UTC

# SLF4j Logging settings.
logging:
  # The default level of all loggers. Can be OFF, ERROR, WARN, INFO, DEBUG, TRACE, or ALL.
  level: ${DEFAULT_LOGLEVEL!'INFO'}

  # Logger-specific levels.
  loggers:
    "org.wcfc.learning": ${LOGLEVEL!'INFO'}
    
  appenders:
      - type: console
        threshold: ALL
        timeZone: UTC
        target: stdout
      - type: file
        currentLogFilename: ./log/wcfc-learning.log
        threshold: ALL
        archive: true
        archivedLogFilenamePattern: ./log/wcfc-learning-%i-%d.log
        maxFileSize: 500MB
        archivedFileCount: 5
        timeZone: UTC
