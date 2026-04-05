import React from 'react';
import { useSubscription, gql } from '@apollo/client';

const TRACKING_SUBSCRIPTION = gql`
  subscription OnTrackingUpdate($trackingId: ID!) {
    trackingUpdates(trackingId: $trackingId) {
      latitude
      longitude
      timestamp
    }
  }
`;

export default function LiveTrackingMap({ trackingId }: { trackingId: string }) {
  const { data, loading, error } = useSubscription(TRACKING_SUBSCRIPTION, {
    variables: { trackingId }
  });

  if (loading) return <div>Waiting for live GPS updates...</div>;
  if (error) return <div>Error connecting to live tracking.</div>;

  const update = data.trackingUpdates;

  return (
    <div style={{ padding: '2rem', border: '2px solid #2ecc71', borderRadius: '8px' }}>
      <h2>Live Tracking: {trackingId} 🚚</h2>
      <div style={{ display: 'flex', gap: '2rem', marginTop: '1rem' }}>
        <div>
          <strong>Current Latitude</strong>
          <p>{update.latitude.toFixed(6)}</p>
        </div>
        <div>
          <strong>Current Longitude</strong>
          <p>{update.longitude.toFixed(6)}</p>
        </div>
        <div>
          <strong>Last Update Time</strong>
          <p>{new Date(update.timestamp).toLocaleTimeString()}</p>
        </div>
      </div>
      
      {/* Mock Map visuals */}
      <div style={{ marginTop: '2rem', height: '300px', background: '#34495e', position: 'relative' }}>
          <div style={{
            position: 'absolute',
            top: '50%',
            left: '50%',
            width: '20px',
            height: '20px',
            background: '#e74c3c',
            borderRadius: '50%',
            transform: 'translate(-50%, -50%)',
            boxShadow: '0 0 10px #e74c3c'
          }}></div>
          <p style={{ color: 'white', textAlign: 'center', paddingTop: '10px' }}>Mock Map Render</p>
      </div>
    </div>
  );
}
