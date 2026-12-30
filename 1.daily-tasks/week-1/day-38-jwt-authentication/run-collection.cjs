const path = require('node:path');
const fs = require('node:fs');
const newman = require(path.resolve(__dirname,
  '../../../2.project/JFS-27-IT-Helpdesk/ticket-service/target/day37-tools/node_modules/newman'));
const envVar = ['EMPLOYEE2','AGENT2','ADMIN','EMPLOYEE','AGENT','TEAM_LEAD'].map(role => {
  const key = 'DAY37_' + role + '_PASSWORD';
  return { key, value: process.env[key] };
});
newman.run({
  collection: require('./day38.postman_collection.json'), envVar,
  timeoutRequest: 15000, ignoreRedirects: true
}, (error, result) => {
  if (error) throw error;
  const {stats, executions, failures} = result.run;
  const lines = executions.map(e => e.item.name + ' | HTTP ' + (e.response?.code ?? 'failed'));
  const summary = stats.requests.total + ' requests, ' + stats.assertions.total +
    ' assertions, ' + failures.length + ' failures';
  console.log(summary);
  if (failures.length || !stats.requests.total) {
    for (const failure of failures) console.error(failure.source.name, failure.error.name);
    process.exitCode = 1;
    return;
  }
  fs.writeFileSync(path.join(__dirname, 'evidence', 'newman.txt'),
    [summary, ...lines].join('\n') + '\n');
});
