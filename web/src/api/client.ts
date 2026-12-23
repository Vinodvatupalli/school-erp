import { keycloak } from '../auth/keycloak';

const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
let demoMode = import.meta.env.VITE_DEMO_MODE === 'true';

export function setDemoMode(enabled: boolean) {
  demoMode = enabled;
}

const DEMO_DATA: Record<string, unknown> = {
  '/api/v1/schools': [
    { id: '22222222-2222-2222-2222-222222222222', name: 'Greenwood International School', code: 'GWH-01', board: 'CBSE', timezone: 'Asia/Kolkata', status: 'ACTIVE' },
    { id: '22222222-2222-2222-2222-222222222223', name: 'Greenwood Junior Campus', code: 'GWH-02', board: 'ICSE', timezone: 'Asia/Kolkata', status: 'ACTIVE' },
  ],
  '/api/v1/applications': [
    { id: 'a1', firstName: 'Ananya', lastName: 'Verma', grade: 'Grade 5', guardianName: 'Rajesh Verma', status: 'SUBMITTED' },
    { id: 'a2', firstName: 'Rohan', lastName: 'Patel', grade: 'Grade 8', guardianName: 'Meera Patel', status: 'APPROVED' },
  ],
  '/api/v1/students': [
    { id: 's1', schoolId: '22222222-2222-2222-2222-222222222222', admissionNo: 'ADM-2026-001', firstName: 'Aarav', lastName: 'Sharma', dateOfBirth: '2015-05-10', status: 'ACTIVE' },
    { id: 's2', schoolId: '22222222-2222-2222-2222-222222222222', admissionNo: 'ADM-2026-002', firstName: 'Diya', lastName: 'Nair', dateOfBirth: '2014-11-22', status: 'ACTIVE' },
    { id: 's3', schoolId: '22222222-2222-2222-2222-222222222222', admissionNo: 'ADM-2026-003', firstName: 'Kabir', lastName: 'Rao', dateOfBirth: '2016-02-14', status: 'ACTIVE' },
  ],
  '/api/v1/invoices': [
    { id: 'inv-1', studentId: 's1', title: 'Tuition Fee — Term 1', netAmount: 22500, dueDate: '2026-12-31', status: 'PENDING' },
    { id: 'inv-2', studentId: 's2', title: 'Tuition Fee — Term 1', netAmount: 25000, dueDate: '2026-12-31', status: 'PAID' },
  ],
  '/api/v1/exams': [
    { id: 'ex-1', name: 'Mid-Term Assessment 2026', maxMarks: 100, published: false },
    { id: 'ex-2', name: 'Unit Test 1', maxMarks: 50, published: true },
  ],
  '/api/v1/routes': [
    { id: 'r-1', name: 'North Campus Express', vehicleNo: 'KA-01-AB-1234' },
    { id: 'r-2', name: 'South Ring Road Shuttle', vehicleNo: 'KA-01-CD-5678' },
  ],
  '/api/v1/employees': [
    { id: 'e-1', fullName: 'Priya Menon', designation: 'Principal', baseSalary: 110000 },
    { id: 'e-2', fullName: 'Rahul Kulkarni', designation: 'Senior Mathematics Teacher', baseSalary: 68000 },
  ],
  '/api/v1/books': [
    { id: 'b-1', isbn: '978-0132350884', title: 'Clean Code', author: 'Robert C. Martin', availableCopies: 4 },
    { id: 'b-2', isbn: '978-0140449136', title: 'The Odyssey', author: 'Homer', availableCopies: 7 },
  ],
  '/api/v1/reports/fee-dues': [
    { invoiceId: 'inv-1', studentId: 's1', netAmount: 22500, status: 'PENDING' },
  ],
};

export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  if (demoMode) {
    if (path.startsWith('/api/v1/attendance/sections/')) {
      return [
        { id: 'att-1', studentId: 's1', attDate: new Date().toISOString().slice(0, 10), status: 'PRESENT' },
        { id: 'att-2', studentId: 's2', attDate: new Date().toISOString().slice(0, 10), status: 'PRESENT' },
        { id: 'att-3', studentId: 's3', attDate: new Date().toISOString().slice(0, 10), status: 'ABSENT' },
      ] as T;
    }
    return (DEMO_DATA[path] ?? []) as T;
  }

  if (keycloak.authenticated) {
    await keycloak.updateToken(30);
  }
  const headers = new Headers(init.headers);
  if (keycloak.token) {
    headers.set('Authorization', `Bearer ${keycloak.token}`);
  }
  if (init.body) {
    headers.set('Content-Type', 'application/json');
  }
  const res = await fetch(`${BASE_URL}${path}`, { ...init, headers });
  if (!res.ok) {
    throw new Error(`Request failed: ${res.status}`);
  }
  return res.status === 204 ? (undefined as T) : res.json();
}
