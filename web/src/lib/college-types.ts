export type RoleCode =
  | "SUPER_ADMIN"
  | "MANAGEMENT"
  | "PRINCIPAL"
  | "ACCOUNTANT"
  | "HR_ADMIN"
  | "FACULTY"
  | "ADMISSION_AGENT"
  | "ASSET_MANAGER"
  | "PARENT"
  | "STUDENT";

export type PortalType = "ADMIN" | "STAFF" | "FACULTY" | "AGENT" | "PARENT" | "STUDENT";

export interface CampusInfo {
  id: string;
  code: string;
  name: string;
  city: string;
  state: string;
  deploymentMode: "AWS_CLOUD" | "ON_PREM";
}

export interface AuthSession {
  accessToken: string;
  user: {
    id: string;
    username: string;
    fullName: string;
    email: string;
    role: RoleCode;
    roleName: string;
    portalType: PortalType;
    campusCode: string;
    campusName: string;
    deploymentMode: "AWS_CLOUD" | "ON_PREM";
    permissions: string[];
  };
  targetRoute: string;
}

export interface StudentRecord {
  id: string;
  admissionNumber: string;
  applicationNumber: string;
  rollNumber: string;
  fullName: string;
  gender: string;
  mobile: string;
  parentName: string;
  village: string;
  mandal: string;
  district: string;
  previousSchool: string;
  previousMarksPercent: number;
  academicYear: string;
  course: string;
  group: "MPC" | "BiPC" | "MEC" | "CEC" | "HEC";
  medium: "English" | "Telugu";
  syllabus: "State" | "Central";
  section: string;
  coachingTrack: "JEE" | "NEET" | "EAMCET" | "CA_CPT" | "REGULAR";
  attendancePercent: number;
  status: "ACTIVE" | "PROMOTED" | "TRANSFERRED" | "WITHDRAWN" | "GRADUATED";
}

export interface AdmissionRecord {
  id: string;
  applicationNumber: string;
  admissionNumber?: string;
  studentName: string;
  parentName: string;
  mobile: string;
  mode: "ONLINE" | "OFFLINE";
  group: "MPC" | "BiPC" | "MEC" | "CEC" | "HEC";
  medium: "English" | "Telugu";
  syllabus: "State" | "Central";
  stage:
    | "LEAD"
    | "ENQUIRY"
    | "COUNSELLING"
    | "APPLICATION"
    | "DOCUMENT_VERIFICATION"
    | "ADMISSION_APPROVAL"
    | "FEE_PAYMENT"
    | "ADMISSION_CONFIRMED";
  documentsVerified: boolean;
  createdAt: string;
}

export interface CrmLead {
  id: string;
  studentName: string;
  parentName: string;
  mobile: string;
  village: string;
  town: string;
  mandal: string;
  district: string;
  previousSchool: string;
  interestedGroup: "MPC" | "BiPC" | "MEC" | "CEC" | "HEC";
  medium: "English" | "Telugu";
  source: "Village" | "Town" | "City" | "School" | "Agent" | "Staff Referral" | "Website" | "Social Media" | "Walk-in" | "Campaign";
  assignedAgent: string;
  campaignName: string;
  stage:
    | "NEW_LEAD"
    | "CONTACTED"
    | "COUNSELLING"
    | "CAMPUS_VISIT"
    | "APPLICATION_STARTED"
    | "APPLICATION_SUBMITTED"
    | "ADMISSION_APPROVED"
    | "FEE_PAID"
    | "ADMISSION_CONFIRMED";
  nextFollowupDate: string;
  remarks: string;
}

export interface CampaignRecord {
  id: string;
  name: string;
  location: string;
  startDate: string;
  endDate: string;
  assignedAgents: string[];
  targetLeads: number;
  actualLeads: number;
  targetAdmissions: number;
  actualAdmissions: number;
  feesCollected: number;
}

export interface FeeAccount {
  id: string;
  studentId: string;
  studentName: string;
  admissionNumber: string;
  group: string;
  schedulePlan: "FULL" | "MONTHLY" | "QUARTERLY" | "SEMESTER" | "CUSTOM";
  totalFee: number;
  discount: number;
  scholarship: number;
  scholarshipName?: string;
  paidAmount: number;
  pendingAmount: number;
  status: "PAID" | "PARTIAL" | "PENDING" | "OVERDUE";
}

export interface PaymentReceipt {
  id: string;
  receiptNumber: string;
  studentName: string;
  admissionNumber: string;
  amount: number;
  mode: "UPI" | "CASH" | "BANK_TRANSFER" | "CARD" | "ONLINE_GATEWAY" | "CHEQUE";
  paidAt: string;
  remarks: string;
}

export interface MarkEntry {
  id: string;
  examName: string;
  studentId: string;
  studentName: string;
  admissionNumber: string;
  group: string;
  subjectName: string;
  maxMarks: number;
  obtainedMarks: number;
  grade: string;
  result: "PASS" | "FAIL";
}

export interface CoachingResult {
  id: string;
  studentName: string;
  track: "JEE_MAIN" | "NEET" | "EAMCET" | "CA_FOUNDATION";
  testName: string;
  testDate: string;
  score: number;
  maxScore: number;
  campusRank: number;
  percentile: number;
  weakSubject: string;
}

export interface TeacherRecord {
  id: string;
  employeeId: string;
  fullName: string;
  department: string;
  designation: string;
  qualification: string;
  assignedClasses: string;
  attendancePercent: number;
  grossSalary: number;
  netSalary: number;
  leaveStatus: "NONE" | "PENDING" | "APPROVED";
}

export interface AssetRecord {
  id: string;
  assetCode: string;
  name: string;
  category: string;
  assignedTo: string;
  location: string;
  warrantyExpiry: string;
  nextMaintenance: string;
  status: "ASSIGNED" | "AVAILABLE" | "MAINTENANCE" | "DISPOSED";
}

export interface HostelRecord {
  id: string;
  studentName: string;
  blockName: string;
  roomBed: string;
  messPlan: string;
  wardenName: string;
  monthlyFee: number;
}

export interface TransportRoute {
  id: string;
  routeCode: string;
  routeName: string;
  vehicleNumber: string;
  driverName: string;
  driverMobile: string;
  capacity: number;
  assignedStudents: number;
  monthlyFee: number;
}

export interface ReferralRecord {
  id: string;
  referredStudent: string;
  parentName: string;
  mobile: string;
  referrerType: string;
  referrerName: string;
  group: string;
  stage: "NEW" | "CONTACTED" | "INTERESTED" | "APPLICATION" | "ADMISSION" | "CONVERTED";
  incentiveAmount: number;
  incentiveStatus: "PENDING" | "APPROVED" | "PAID";
}

export interface AuditEntry {
  id: string;
  timestamp: string;
  actor: string;
  role: string;
  module: string;
  action: string;
  summary: string;
}

export interface ErpSnapshot {
  campus: CampusInfo;
  lowAttendanceThreshold: number;
  students: StudentRecord[];
  admissions: AdmissionRecord[];
  leads: CrmLead[];
  campaigns: CampaignRecord[];
  fees: FeeAccount[];
  payments: PaymentReceipt[];
  marks: MarkEntry[];
  coachingTests: CoachingResult[];
  teachers: TeacherRecord[];
  assets: AssetRecord[];
  hostels: HostelRecord[];
  transportRoutes: TransportRoute[];
  referrals: ReferralRecord[];
  notifications: { id: string; channel: string; title: string; message: string; time: string }[];
  auditLogs: AuditEntry[];
}
