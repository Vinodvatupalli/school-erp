import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Box, Card, CardContent, CircularProgress, Table, TableBody, TableCell, TableHead, TableRow } from '@mui/material';
import { api } from '../../api/client';
import { PageHeader } from '../../components/PageHeader';

interface Employee {
  id: string;
  fullName: string;
  designation: string;
  baseSalary: number;
}

export const HrPage: React.FC = () => {
  const { data, isLoading, error } = useQuery({
    queryKey: ['employees'],
    queryFn: () => api<Employee[]>('/api/v1/employees'),
  });

  return (
    <Box>
      <PageHeader title="HR & Payroll" subtitle="Staff directory, leave requests, and salary runs" />
      {isLoading && <CircularProgress />}
      {error && <Alert severity="error">{(error as Error).message}</Alert>}
      {data && (
        <Card>
          <CardContent>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Name</TableCell>
                  <TableCell>Designation</TableCell>
                  <TableCell>Base Salary</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {data.map((emp) => (
                  <TableRow key={emp.id}>
                    <TableCell>{emp.fullName}</TableCell>
                    <TableCell>{emp.designation}</TableCell>
                    <TableCell>{emp.baseSalary}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      )}
    </Box>
  );
};
