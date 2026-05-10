// ─── AUTH ───────────────────────────────────────────────────────────────────
export interface AuthRequest { username: string; password: string; }
export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
  name?: string;
  phone?: string;
  role: string;
}
export interface AuthResponse {
  accessToken: string;
  tokenType?: string;
  expiresIn?: number;
  username: string;
  name?: string;
  role?: string;
  phone?: string;
}
export interface UserResponse { username: string; roles: string; }

// ─── AUDIT (gateway-side) ────────────────────────────────────────────────────
export interface AuditLog {
  auditId: number;
  userId: number | null;
  username: string;
  action: string;        // LOGIN_SUCCESS, LOGIN_FAILED, REGISTER, API_ACCESS, SYSTEM_INIT, ...
  resource: string;      // The HTTP path that was accessed
  timestamp: string;     // ISO LocalDateTime
  metadata?: string | null; // Optional JSON string
}

// Spring Data Page<AuditLog> wrapper
export interface AuditLogPage {
  content: AuditLog[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;        // current page (0-indexed)
  numberOfElements: number;
  first?: boolean;
  last?: boolean;
  empty?: boolean;
}

// ─── POLICY ─────────────────────────────────────────────────────────────────
export type PolicyStatus = 'ACTIVE' | 'INACTIVE' | 'EXPIRED' | 'CANCELLED';
export type ProductType = 'AUTO' | 'HOME' | 'HEALTH' | 'LIFE';

export interface PolicyRequest {
  policyNumber: string;
  customerId: number;
  productType: ProductType;
  effectiveDate: string;
  expiryDate: string;
  status: PolicyStatus;
}
export interface CoverageRequest {
  policyId: number;
  coverageType: string;
  limitAmount: number;
  deductible: number;
  exclusionsJson: string;
}
export interface CoverageResponse {
  coverageId: number;
  policyId: number;
  coverageType: string;
  limitAmount: number;
  deductible: number;
  exclusionsJson: string;
}
export interface PolicyResponse {
  policyId: number;
  policyNumber: string;
  customerId: number;
  productType: ProductType;
  effectiveDate: string;
  expiryDate: string;
  status: PolicyStatus;
  coverages: CoverageResponse[];
}

// ─── CLAIM (FNOL) ────────────────────────────────────────────────────────────
export interface ClaimRequest {
  policyId: number;
  reportedByUserId: number;
  lossDate: string;
  lossType: string;
  lossDescription: string;
}
export interface ClaimResponse {
  claimId: number;
  policyId: number;
  reportedByUserId: number;
  lossDate: string;
  lossType: string;
  lossDescription: string;
  reportedDate: string;
  status: string;
}

// ─── ASSESSMENT ──────────────────────────────────────────────────────────────
export type AssessmentStatus = 'OPEN' | 'CLOSED' | 'PENDING' | 'IN_PROGRESS' | 'COMPLETED';

export interface AssessmentRequest {
  claimId: number;
  assessorId: number;
  assessmentDate: string;
  estimatedLoss: number;
  notes?: string;
  status: AssessmentStatus;
}
export interface AssessmentResponse {
  assessmentId: number;
  claimId: number;
  assessorId: number;
  assessmentDate: string;
  estimatedLoss: number;
  notes: string;
  status: AssessmentStatus;
}

// ─── FRAUD CHECK ─────────────────────────────────────────────────────────────
export type FraudStatus = 'OPEN' | 'UNDER_REVIEW' | 'RESOLVED' | 'ESCALATED';
export type FraudSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export interface FraudCheckRequest {
  claimId: number;
  ruleTriggered: string;
  severity: FraudSeverity;
  flaggedDate: string;
  status: FraudStatus;
}
export interface FraudCheckResponse {
  fraudId: number;
  claimId: number;
  ruleTriggered: string;
  severity: FraudSeverity;
  flaggedDate: string;
  status: FraudStatus;
}

// ─── ADJUDICATION ────────────────────────────────────────────────────────────
// Backend Decision enum is mixed-case (Approve/Reject/Partial) — match exactly.
export type Decision = 'Approve' | 'Reject' | 'Partial';

export interface AdjudicationRequest {
  claimId: number;
  decision: Decision;
  decisionDate: string;
  approverId: number;
  reason: string;
}
export interface AdjudicationResponse {
  adjudicationId: number;
  claimId: number;
  decision: Decision;
  decisionDate: string;
  approverId: number;
  reason: string;
}

// ─── SETTLEMENT ──────────────────────────────────────────────────────────────
export type SettlementStatus = 'INITIATED' | 'COMPLETED';

export interface SettlementRequest {
  claimId: number;
  approvedAmount: number;
  settlementDate: string;
  status: SettlementStatus;
}
export interface SettlementResponse {
  settlementId: number;
  claimId: number;
  approvedAmount: number;
  settlementDate: string;
  status: SettlementStatus;
}

// ─── NOTIFICATION ────────────────────────────────────────────────────────────
export type NotificationCategory = 'CLAIM' | 'ASSESSMENT' | 'PAYMENT' | 'FRAUD';
export type NotificationStatus = 'UNREAD' | 'READ' | 'DISMISSED';

export interface NotificationRequest {
  userId: number;
  message: string;
  category: NotificationCategory;
  status: NotificationStatus;
}
export interface NotificationResponse {
  notificationId: number;
  userId: number;
  message: string;
  category: NotificationCategory;
  status: NotificationStatus;
  createdDate: string;
}

// ─── ANALYTICS ───────────────────────────────────────────────────────────────
export type ReportScope = 'PRODUCT' | 'REGION' | 'PERIOD';
export type ReportStatus = 'GENERATED' | 'PUBLISHED' | 'ARCHIVED';

export interface ReportRequest {
  scope: ReportScope;
  scopeValue: string;
  totalClaims?: number;
  approvedClaims?: number;
  rejectedClaims?: number;
  settledClaims?: number;
  totalAmountPaid?: number;
  averageTAT?: number;
  totalFraudFlags?: number;
}
export interface ReportResponse {
  reportId: number;
  scope: ReportScope;
  scopeValue: string;
  totalClaims: number;
  approvedClaims: number;
  rejectedClaims: number;
  settledClaims: number;
  totalAmountPaid: number;
  averageTAT: number;
  lossRatio: number;
  denialRate: number;
  totalFraudFlags: number;
  generatedDate: string;
  status: ReportStatus;
}
export interface NetworkSummaryResponse {
  totalClaims: number;
  totalAssessments: number;
  totalAdjudications: number;
  totalFraudChecks: number;
  totalPolicies: number;
  totalSettlements: number;
  [key: string]: any;
}

// ─── DOCUMENTS ──────────────────────────────────────────────────────────────
export type VerificationStatus = 'PENDING' | 'VERIFIED' | 'REJECTED';
export interface DocumentResponse {
  docId: number;
  claimId: number;
  documentType: string;
  fileUri: string;
  originalFileName: string;
  fileSize: number;
  fileType: string;
  uploadedDate: string;
  verificationStatus: VerificationStatus;
}

// ─── PAYMENTS ───────────────────────────────────────────────────────────────
export type PaymentMethod = 'BANK_TRANSFER' | 'CHEQUE';
export type PaymentStatus = 'PENDING' | 'COMPLETED' | 'FAILED';
export interface PaymentRequest {
  settlementId: number;
  amount: number;
  paymentMethod: PaymentMethod;
  paymentDate: string;
  status: PaymentStatus;
}
export interface PaymentResponse {
  paymentId: number;
  settlementId: number;
  amount: number;
  paymentMethod: PaymentMethod;
  paymentDate: string;
  status: PaymentStatus;
}

// ─── RECOVERIES ─────────────────────────────────────────────────────────────
export type RecoveryType = 'SUBROGATION' | 'SALVAGE';
export type RecoveryStatus = 'PENDING' | 'COMPLETED' | 'FAILED';
export interface RecoveryRequest {
  claimId: number;
  recoveryType: RecoveryType;
  amountRecovered: number;
  recoveryDate: string;
  status: RecoveryStatus;
}
export interface RecoveryResponse {
  recoveryId: number;
  claimId: number;
  recoveryType: RecoveryType;
  amountRecovered: number;
  recoveryDate: string;
  status: RecoveryStatus;
}

// ─── ADJUSTER TASKS ─────────────────────────────────────────────────────────
export type TaskStatus = 'OPEN' | 'CLOSED' | 'PENDING' | 'IN_PROGRESS' | 'COMPLETED';
export interface AdjusterTaskRequest {
  claimId: number;
  adjusterId: number;
  taskDescription: string;
  dueDate: string;
  status: TaskStatus;
}
export interface AdjusterTaskResponse {
  taskId: number;
  claimId: number;
  adjusterId: number;
  taskDescription: string;
  dueDate: string;
  status: TaskStatus;
}

// ─── INVESTIGATIONS ──────────────────────────────────────────────────────────
export type InvestigationStatus = 'OPEN' | 'CLOSED' | 'PENDING' | 'IN_PROGRESS' | 'COMPLETED';
export interface InvestigationRequest {
  claimId: number;
  investigatorId: number;
  investigationDate: string;
  findings?: string;
  riskScore: number;
  status: InvestigationStatus;
}
export interface InvestigationResponse {
  investigationId: number;
  claimId: number;
  investigatorId: number;
  investigationDate: string;
  findings: string;
  riskScore: number;
  status: InvestigationStatus;
}

// ─── COMPLIANCE ──────────────────────────────────────────────────────────────
export type ComplianceCheckType = 'REGULATORY' | 'KYC' | 'AML';
export type ComplianceResult = 'PASS' | 'FAIL';
export interface ComplianceRecordRequest {
  claimId: number;
  checkType: ComplianceCheckType;
  result: ComplianceResult;
  checkedDate: string;
  notes: string;
}
export interface ComplianceRecordResponse {
  complianceId: number;
  claimId: number;
  checkType: ComplianceCheckType;
  result: ComplianceResult;
  checkedDate: string;
  notes: string;
}
