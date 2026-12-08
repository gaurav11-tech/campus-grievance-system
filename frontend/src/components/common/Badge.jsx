import React from 'react';

const Badge = ({ type, text }) => {
  const badgeClass = `badge badge-${text}`;
  return (
    <span className={badgeClass}>
      {text ? text.replace('_', ' ') : ''}
    </span>
  );
};

export default Badge;
