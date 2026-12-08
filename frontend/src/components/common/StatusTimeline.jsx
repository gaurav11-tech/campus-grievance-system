import React from 'react';
import ComplaintTimeline from './ComplaintTimeline';

const StatusTimeline = ({ history = [], updates = [], complaintId, currentUser, onUpdateAdded }) => {
  return (
    <ComplaintTimeline
      history={history}
      updates={updates}
      complaintId={complaintId}
      currentUser={currentUser}
      onUpdateAdded={onUpdateAdded}
    />
  );
};

export default StatusTimeline;
