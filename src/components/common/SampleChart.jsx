import React from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts';

const data = [
  { name: 'Mon', listings: 12 },
  { name: 'Tue', listings: 18 },
  { name: 'Wed', listings: 8 },
  { name: 'Thu', listings: 20 },
  { name: 'Fri', listings: 14 }
];

const SampleChart = () => (
  <div style={{ width: '100%', height: 250 }}>
    <ResponsiveContainer>
      <BarChart data={data} margin={{ top: 10, right: 20, left: 0, bottom: 5 }}>
        <XAxis dataKey="name" />
        <YAxis />
        <Tooltip />
        <Bar dataKey="listings" fill="#008080" />
      </BarChart>
    </ResponsiveContainer>
  </div>
);

export default SampleChart;

