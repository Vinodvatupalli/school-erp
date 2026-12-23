import React from 'react';
import { Chip } from '@mui/material';

const STATUS_STYLES: Record<string, { bg: string; color: string }> = {
  ACTIVE: { bg: '#ECFDF5', color: '#047857' },
  APPROVED: { bg: '#ECFDF5', color: '#047857' },
  PAID: { bg: '#ECFDF5', color: '#047857' },
  PRESENT: { bg: '#ECFDF5', color: '#047857' },
  PUBLISHED: { bg: '#ECFDF5', color: '#047857' },
  PENDING: { bg: '#FFFBEB', color: '#B45309' },
  SUBMITTED: { bg: '#FFFBEB', color: '#B45309' },
  DRAFT: { bg: '#F1F5F9', color: '#475569' },
  ABSENT: { bg: '#FFF1F2', color: '#BE123C' },
};

export const StatusChip: React.FC<{ status: string }> = ({ status }) => {
  const key = status.toUpperCase();
  const style = STATUS_STYLES[key] ?? { bg: '#F1F5F9', color: '#475569' };
  return (
    <Chip
      label={status}
      size="small"
      sx={{
        bgcolor: style.bg,
        color: style.color,
        fontWeight: 600,
        fontSize: '0.72rem',
        height: 24,
        borderRadius: '6px',
      }}
    />
  );
};
