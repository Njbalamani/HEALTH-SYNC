import type {
  AdminUser,
  AnalyticsSummary,
  Appointment,
  AuditLog,
  Bed,
  Doctor,
  Invoice,
  InsuranceClaim,
  InsurancePolicy,
  InventoryItem,
  LabRequest,
  MedicalRecord,
  Patient,
  Ward
} from '../types';

export const mockPatients: Patient[] = [
  { id: 1, name: 'Amelia Johnson', mrn: 'MRN-100284', age: 34, gender: 'Female', phone: '+1 415 204 1182', email: 'amelia.johnson@example.com', status: 'Admitted', ward: 'North Wing', admittedAt: '2026-11-28' },
  { id: 2, name: 'Noah Williams', mrn: 'MRN-100317', age: 52, gender: 'Male', phone: '+1 415 204 2290', email: 'noah.williams@example.com', status: 'Observation', ward: 'East Wing', admittedAt: '2026-11-29' },
  { id: 3, name: 'Sophia Chen', mrn: 'MRN-100402', age: 27, gender: 'Female', phone: '+1 415 204 3361', email: 'sophia.chen@example.com', status: 'Outpatient', ward: 'Ambulatory', admittedAt: '2026-11-30' },
  { id: 4, name: 'Liam Patel', mrn: 'MRN-100511', age: 61, gender: 'Male', phone: '+1 415 204 4418', email: 'liam.patel@example.com', status: 'Admitted', ward: 'West Wing', admittedAt: '2026-11-26' },
  { id: 5, name: 'Olivia Brooks', mrn: 'MRN-100638', age: 45, gender: 'Female', phone: '+1 415 204 5534', email: 'olivia.brooks@example.com', status: 'Discharged', ward: 'North Wing', admittedAt: '2026-11-22' },
  { id: 6, name: 'Ethan Garcia', mrn: 'MRN-100742', age: 39, gender: 'Male', phone: '+1 415 204 6619', email: 'ethan.garcia@example.com', status: 'Observation', ward: 'East Wing', admittedAt: '2026-11-29' },
  { id: 7, name: 'Mia Thompson', mrn: 'MRN-100819', age: 30, gender: 'Female', phone: '+1 415 204 7742', email: 'mia.thompson@example.com', status: 'Outpatient', ward: 'Ambulatory', admittedAt: '2026-11-30' },
  { id: 8, name: 'Lucas Martin', mrn: 'MRN-100904', age: 58, gender: 'Male', phone: '+1 415 204 8875', email: 'lucas.martin@example.com', status: 'Admitted', ward: 'West Wing', admittedAt: '2026-11-27' }
];

export const mockAppointments: Appointment[] = [
  { id: 1, patientName: 'Amelia Johnson', doctorName: 'Dr. Hannah Reed', date: '2026-12-01', time: '09:00', department: 'Cardiology', type: 'Follow-up', status: 'Confirmed', notes: 'Bring current medication list.' },
  { id: 2, patientName: 'Noah Williams', doctorName: 'Dr. Marcus Lee', date: '2026-12-01', time: '09:30', department: 'Neurology', type: 'Consultation', status: 'Checked In', notes: 'Arrive fifteen minutes early.' },
  { id: 3, patientName: 'Sophia Chen', doctorName: 'Dr. Priya Nair', date: '2026-12-01', time: '10:15', department: 'Dermatology', type: 'Follow-up', status: 'Confirmed', notes: 'bring previous reports' },
  { id: 4, patientName: 'Liam Patel', doctorName: 'Dr. Daniel Foster', date: '2026-12-01', time: '11:00', department: 'Orthopedics', type: 'Procedure Review', status: 'In Progress', notes: 'Review imaging results.' },
  { id: 5, patientName: 'Olivia Brooks', doctorName: 'Dr. Hannah Reed', date: '2026-12-01', time: '13:00', department: 'Cardiology', type: 'Routine Check', status: 'Completed', notes: 'Discharge planning review.' },
  { id: 6, patientName: 'Ethan Garcia', doctorName: 'Dr. Marcus Lee', date: '2026-12-01', time: '14:30', department: 'Neurology', type: 'Follow-up', status: 'Confirmed', notes: 'Bring insurance card.' },
  { id: 7, patientName: 'Mia Thompson', doctorName: 'Dr. Priya Nair', date: '2026-12-01', time: '15:15', department: 'Dermatology', type: 'Consultation', status: 'Cancelled', notes: 'Rescheduled by patient.' },
  { id: 8, patientName: 'Lucas Martin', doctorName: 'Dr. Daniel Foster', date: '2026-12-01', time: '16:00', department: 'Orthopedics', type: 'Follow-up', status: 'Confirmed', notes: 'Mobility assessment.' }
];

export const mockDoctors: Doctor[] = [
  { id: 1, name: 'Dr. Hannah Reed', specialty: 'Cardiology', department: 'Heart Center', licenseNumber: 'MED-48210', email: 'hannah.reed@healthsync.test', phone: '+1 415 220 1101', status: 'Available', experienceYears: 14 },
  { id: 2, name: 'Dr. Marcus Lee', specialty: 'Neurology', department: 'Neurosciences', licenseNumber: 'MED-48211', email: 'marcus.lee@healthsync.test', phone: '+1 415 220 1102', status: 'In Surgery', experienceYears: 11 },
  { id: 3, name: 'Dr. Priya Nair', specialty: 'Dermatology', department: 'Skin Health', licenseNumber: 'MED-48212', email: 'priya.nair@healthsync.test', phone: '+1 415 220 1103', status: 'Available', experienceYears: 9 },
  { id: 4, name: 'Dr. Daniel Foster', specialty: 'Orthopedics', department: 'Musculoskeletal', licenseNumber: 'MED-48213', email: 'daniel.foster@healthsync.test', phone: '+1 415 220 1104', status: 'On Leave', experienceYears: 17 },
  { id: 5, name: 'Dr. Elena Silva', specialty: 'Internal Medicine', department: 'General Medicine', licenseNumber: 'MED-48214', email: 'elena.silva@healthsync.test', phone: '+1 415 220 1105', status: 'Available', experienceYears: 8 },
  { id: 6, name: 'Dr. Omar Haddad', specialty: 'Pediatrics', department: 'Children’s Health', licenseNumber: 'MED-48215', email: 'omar.haddad@healthsync.test', phone: '+1 415 220 1106', status: 'Available', experienceYears: 12 }
];

export const mockMedicalRecords: MedicalRecord[] = [
  { id: 1, patientName: 'Amelia Johnson', recordNumber: 'REC-88214', visitDate: '2026-11-28', clinician: 'Dr. Hannah Reed', department: 'Cardiology', summary: 'Routine review completed; follow-up scheduled.', status: 'Signed' },
  { id: 2, patientName: 'Noah Williams', recordNumber: 'REC-88215', visitDate: '2026-11-29', clinician: 'Dr. Marcus Lee', department: 'Neurology', summary: 'Consultation notes finalized and shared with care team.', status: 'Pending' },
  { id: 3, patientName: 'Sophia Chen', recordNumber: 'REC-88216', visitDate: '2026-11-30', clinician: 'Dr. Priya Nair', department: 'Dermatology', summary: 'Follow-up documentation awaiting signature.', status: 'Draft' },
  { id: 4, patientName: 'Liam Patel', recordNumber: 'REC-88217', visitDate: '2026-11-28', clinician: 'Dr. Daniel Foster', department: 'Orthopedics', summary: 'Procedure review documented for rounds.', status: 'Signed' },
  { id: 5, patientName: 'Olivia Brooks', recordNumber: 'REC-88218', visitDate: '2026-11-22', clinician: 'Dr. Hannah Reed', department: 'Cardiology', summary: 'Discharge summary completed.', status: 'Signed' },
  { id: 6, patientName: 'Ethan Garcia', recordNumber: 'REC-88219', visitDate: '2026-11-29', clinician: 'Dr. Marcus Lee', department: 'Neurology', summary: 'Observational notes updated by nursing team.', status: 'Pending' }
];

export const mockInventory: InventoryItem[] = [
  { id: 1, name: 'IV Administration Set', category: 'Consumables', sku: 'IV-SET-100', quantity: 240, unit: 'units', reorderLevel: 75, expiryDate: '2028-04-30', status: 'In Stock' },
  { id: 2, name: 'Surgical Gloves', category: 'Surgical', sku: 'GLV-202', quantity: 48, unit: 'boxes', reorderLevel: 60, expiryDate: '2027-09-15', status: 'Low Stock' },
  { id: 3, name: 'Sterile Gauze Pads', category: 'Wound Care', sku: 'GAZ-118', quantity: 520, unit: 'packs', reorderLevel: 120, expiryDate: '2028-02-28', status: 'In Stock' },
  { id: 4, name: 'Digital Thermometer', category: 'Devices', sku: 'THR-330', quantity: 36, unit: 'units', reorderLevel: 20, expiryDate: '2030-01-31', status: 'In Stock' },
  { id: 5, name: 'Normal Saline 500ml', category: 'Fluids', sku: 'NS-500', quantity: 12, unit: 'cases', reorderLevel: 30, expiryDate: '2027-05-31', status: 'Critical' },
  { id: 6, name: 'Disposable Masks', category: 'PPE', sku: 'MSK-410', quantity: 380, unit: 'boxes', reorderLevel: 100, expiryDate: '2028-08-31', status: 'In Stock' }
];

export const mockLabRequests: LabRequest[] = [
  { id: 1, patientName: 'Amelia Johnson', testName: 'Complete Blood Count', orderedBy: 'Dr. Hannah Reed', priority: 'Routine', status: 'Completed', requestedAt: '2026-11-30 07:20', resultDue: '2026-11-30 10:00' },
  { id: 2, patientName: 'Noah Williams', testName: 'Metabolic Panel', orderedBy: 'Dr. Marcus Lee', priority: 'Urgent', status: 'In Progress', requestedAt: '2026-11-30 08:05', resultDue: '2026-11-30 09:30' },
  { id: 3, patientName: 'Sophia Chen', testName: 'Skin Biopsy Prep', orderedBy: 'Dr. Priya Nair', priority: 'Routine', status: 'Scheduled', requestedAt: '2026-11-30 09:10', resultDue: '2026-12-01 09:00' },
  { id: 4, patientName: 'Liam Patel', testName: 'Imaging Review', orderedBy: 'Dr. Daniel Foster', priority: 'Urgent', status: 'Completed', requestedAt: '2026-11-29 15:40', resultDue: '2026-11-30 08:00' },
  { id: 5, patientName: 'Ethan Garcia', testName: 'Neurology Panel', orderedBy: 'Dr. Marcus Lee', priority: 'Routine', status: 'Sample Collected', requestedAt: '2026-11-30 08:45', resultDue: '2026-12-01 12:00' },
  { id: 6, patientName: 'Lucas Martin', testName: 'Mobility Lab Review', orderedBy: 'Dr. Daniel Foster', priority: 'Routine', status: 'Scheduled', requestedAt: '2026-11-30 10:15', resultDue: '2026-12-02 10:00' }
];

export const mockInvoices: Invoice[] = [
  { id: 1, invoiceNumber: 'INV-2026-1082', patientName: 'Amelia Johnson', amount: 1840, currency: 'USD', status: 'Paid', issuedAt: '2026-11-28', dueDate: '2026-12-12', method: 'Card' },
  { id: 2, invoiceNumber: 'INV-2026-1083', patientName: 'Noah Williams', amount: 3260, currency: 'USD', status: 'Pending', issuedAt: '2026-11-29', dueDate: '2026-12-13', method: 'Insurance' },
  { id: 3, invoiceNumber: 'INV-2026-1084', patientName: 'Sophia Chen', amount: 640, currency: 'USD', status: 'Paid', issuedAt: '2026-11-30', dueDate: '2026-12-14', method: 'Card' },
  { id: 4, invoiceNumber: 'INV-2026-1085', patientName: 'Liam Patel', amount: 5120, currency: 'USD', status: 'Overdue', issuedAt: '2026-11-20', dueDate: '2026-11-30', method: 'Bank Transfer' },
  { id: 5, invoiceNumber: 'INV-2026-1086', patientName: 'Olivia Brooks', amount: 2280, currency: 'USD', status: 'Paid', issuedAt: '2026-11-22', dueDate: '2026-12-06', method: 'Insurance' },
  { id: 6, invoiceNumber: 'INV-2026-1087', patientName: 'Ethan Garcia', amount: 1490, currency: 'USD', status: 'Pending', issuedAt: '2026-11-29', dueDate: '2026-12-13', method: 'Card' }
];

export const mockPolicies: InsurancePolicy[] = [
  { id: 1, policyNumber: 'POL-88201', patientName: 'Amelia Johnson', provider: 'BlueCross Health', plan: 'Select PPO', coverage: '85%', status: 'Active', validUntil: '2027-06-30' },
  { id: 2, policyNumber: 'POL-88202', patientName: 'Noah Williams', provider: 'Meridian Care', plan: 'Complete HMO', coverage: '90%', status: 'Active', validUntil: '2027-03-31' },
  { id: 3, policyNumber: 'POL-88203', patientName: 'Sophia Chen', provider: 'BlueCross Health', plan: 'Essential PPO', coverage: '80%', status: 'Pending', validUntil: '2027-01-31' },
  { id: 4, policyNumber: 'POL-88204', patientName: 'Liam Patel', provider: 'Northstar Health', plan: 'Premier Plus', coverage: '95%', status: 'Active', validUntil: '2028-01-31' },
  { id: 5, policyNumber: 'POL-88205', patientName: 'Olivia Brooks', provider: 'Meridian Care', plan: 'Complete HMO', coverage: '90%', status: 'Expired', validUntil: '2026-10-31' },
  { id: 6, policyNumber: 'POL-88206', patientName: 'Ethan Garcia', provider: 'Northstar Health', plan: 'Select HMO', coverage: '75%', status: 'Active', validUntil: '2027-11-30' }
];

export const mockClaims: InsuranceClaim[] = [
  { id: 1, claimNumber: 'CLM-44018', patientName: 'Amelia Johnson', provider: 'BlueCross Health', amount: 1840, status: 'Approved', submittedAt: '2026-11-28' },
  { id: 2, claimNumber: 'CLM-44019', patientName: 'Noah Williams', provider: 'Meridian Care', amount: 3260, status: 'Under Review', submittedAt: '2026-11-29' },
  { id: 3, claimNumber: 'CLM-44020', patientName: 'Liam Patel', provider: 'Northstar Health', amount: 5120, status: 'Approved', submittedAt: '2026-11-25' },
  { id: 4, claimNumber: 'CLM-44021', patientName: 'Olivia Brooks', provider: 'Meridian Care', amount: 2280, status: 'Paid', submittedAt: '2026-11-22' },
  { id: 5, claimNumber: 'CLM-44022', patientName: 'Ethan Garcia', provider: 'Northstar Health', amount: 1490, status: 'Draft', submittedAt: '2026-11-30' },
  { id: 6, claimNumber: 'CLM-44023', patientName: 'Lucas Martin', provider: 'BlueCross Health', amount: 2740, status: 'Rejected', submittedAt: '2026-11-21' }
];

export const mockBeds: Bed[] = [
  { id: 1, bedNumber: 'N-101', ward: 'North Wing', room: '101', type: 'Standard', status: 'Occupied', patientName: 'Amelia Johnson' },
  { id: 2, bedNumber: 'N-102', ward: 'North Wing', room: '101', type: 'Standard', status: 'Available', patientName: '' },
  { id: 3, bedNumber: 'E-201', ward: 'East Wing', room: '201', type: 'Monitoring', status: 'Occupied', patientName: 'Noah Williams' },
  { id: 4, bedNumber: 'E-202', ward: 'East Wing', room: '202', type: 'Monitoring', status: 'Cleaning', patientName: '' },
  { id: 5, bedNumber: 'W-301', ward: 'West Wing', room: '301', type: 'Private', status: 'Occupied', patientName: 'Liam Patel' },
  { id: 6, bedNumber: 'W-302', ward: 'West Wing', room: '302', type: 'Private', status: 'Reserved', patientName: '' },
  { id: 7, bedNumber: 'S-401', ward: 'South Wing', room: '401', type: 'Observation', status: 'Available', patientName: '' },
  { id: 8, bedNumber: 'S-402', ward: 'South Wing', room: '402', type: 'Observation', status: 'Occupied', patientName: 'Lucas Martin' }
];

export const mockWards: Ward[] = [
  { id: 1, name: 'North Wing', department: 'General Medicine', totalBeds: 24, occupiedBeds: 18, status: 'Operational' },
  { id: 2, name: 'East Wing', department: 'Neurosciences', totalBeds: 20, occupiedBeds: 15, status: 'Operational' },
  { id: 3, name: 'West Wing', department: 'Orthopedics', totalBeds: 18, occupiedBeds: 12, status: 'Operational' },
  { id: 4, name: 'South Wing', department: 'Observation', totalBeds: 16, occupiedBeds: 9, status: 'Operational' },
  { id: 5, name: 'Critical Care', department: 'Critical Care', totalBeds: 12, occupiedBeds: 10, status: 'High Occupancy' }
];

export const mockAdminUsers: AdminUser[] = [
  { id: 1, name: 'Avery Morgan', email: 'avery.morgan@healthsync.test', roles: ['SUPER_ADMIN'], status: 'Active', lastActive: '2026-11-30 10:24' },
  { id: 2, name: 'Jordan Blake', email: 'jordan.blake@healthsync.test', roles: ['HOSPITAL_ADMIN'], status: 'Active', lastActive: '2026-11-30 09:58' },
  { id: 3, name: 'Hannah Reed', email: 'hannah.reed@healthsync.test', roles: ['DOCTOR'], status: 'Active', lastActive: '2026-11-30 08:41' },
  { id: 4, name: 'Casey Rivera', email: 'casey.rivera@healthsync.test', roles: ['NURSE'], status: 'Active', lastActive: '2026-11-30 10:02' },
  { id: 5, name: 'Taylor Kim', email: 'taylor.kim@healthsync.test', roles: ['RECEPTIONIST'], status: 'Invited', lastActive: '2026-11-29 16:30' },
  { id: 6, name: 'Riley Hudson', email: 'riley.hudson@healthsync.test', roles: ['PHARMACIST'], status: 'Active', lastActive: '2026-11-30 09:12' },
  { id: 7, name: 'Morgan Price', email: 'morgan.price@healthsync.test', roles: ['BILLING_OFFICER'], status: 'Active', lastActive: '2026-11-30 07:52' }
];

export const mockAuditLogs: AuditLog[] = [
  { id: 1, actor: 'Avery Morgan', action: 'USER_ROLE_UPDATED', resource: 'admin/users/4', timestamp: '2026-11-30 10:24', status: 'Success', ipAddress: '192.168.10.24' },
  { id: 2, actor: 'Jordan Blake', action: 'PATIENT_ADMITTED', resource: 'patients/8', timestamp: '2026-11-30 09:58', status: 'Success', ipAddress: '192.168.10.31' },
  { id: 3, actor: 'Casey Rivera', action: 'APPOINTMENT_CHECKED_IN', resource: 'appointments/2', timestamp: '2026-11-30 09:12', status: 'Success', ipAddress: '192.168.12.18' },
  { id: 4, actor: 'Riley Hudson', action: 'INVENTORY_ADJUSTED', resource: 'pharmacy/inventory/2', timestamp: '2026-11-30 08:45', status: 'Success', ipAddress: '192.168.14.42' },
  { id: 5, actor: 'Unknown User', action: 'LOGIN_ATTEMPT', resource: 'auth/login', timestamp: '2026-11-30 07:31', status: 'Failed', ipAddress: '203.0.113.18' },
  { id: 6, actor: 'Morgan Price', action: 'INVOICE_UPDATED', resource: 'billing/invoices/4', timestamp: '2026-11-29 17:20', status: 'Success', ipAddress: '192.168.16.09' }
];

export const mockAnalytics: AnalyticsSummary = {
  totalPatients: 1284,
  dailyAppointments: 96,
  availableDoctors: 42,
  bedOccupancyRate: 78.4,
  inventoryItems: 318,
  labRequests: 57,
  revenue: 482600,
  departmentStats: [
    { name: 'Cardiology', patients: 284, appointments: 22 },
    { name: 'Neurology', patients: 198, appointments: 18 },
    { name: 'Orthopedics', patients: 246, appointments: 21 },
    { name: 'General Medicine', patients: 356, appointments: 25 },
    { name: 'Pediatrics', patients: 200, appointments: 10 }
  ]
};

export const mockRevenueTrend = [
  { month: 'Jun', revenue: 382000, expenses: 246000 },
  { month: 'Jul', revenue: 411000, expenses: 258000 },
  { month: 'Aug', revenue: 398000, expenses: 263000 },
  { month: 'Sep', revenue: 442000, expenses: 271000 },
  { month: 'Oct', revenue: 461000, expenses: 279000 },
  { month: 'Nov', revenue: 482600, expenses: 288000 }
];

export const mockAppointmentTrend = [
  { day: 'Mon', appointments: 74, completed: 68 },
  { day: 'Tue', appointments: 88, completed: 81 },
  { day: 'Wed', appointments: 92, completed: 86 },
  { day: 'Thu', appointments: 84, completed: 79 },
  { day: 'Fri', appointments: 96, completed: 88 },
  { day: 'Sat', appointments: 48, completed: 44 },
  { day: 'Sun', appointments: 31, completed: 28 }
];
