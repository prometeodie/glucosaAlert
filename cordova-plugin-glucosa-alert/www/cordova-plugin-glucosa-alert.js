var exec = require('cordova/exec');

exports.setAlarmEnabled = function(enabled, success, error) {
    exec(success, error, 'GlucoseAlert', 'setAlarmEnabled', [enabled]);
};

exports.stopAlarm = function(success, error) {
    exec(success, error, 'GlucoseAlert', 'stopAlarm', []);
};

exports.getAlarmState = function(success, error) {
    exec(success, error, 'GlucoseAlert', 'getAlarmState', []);
};

exports.isAlarmPlaying = function(success, error) {
    exec(success, error, 'GlucoseAlert', 'isAlarmPlaying', []);
};
