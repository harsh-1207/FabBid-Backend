-- FabBid PostgreSQL schema for a NEW database/schema.
-- Set search_path to the same existing DB_SCHEMA used by every service before running.
-- Run with psql -v ON_ERROR_STOP=1; do not run on an existing application schema without review.
BEGIN;

CREATE TABLE auction_bids (
  id UUID NOT NULL,
  auction_id UUID NOT NULL,
  supplier_company_id UUID NOT NULL,
  amount NUMERIC(18,2) NOT NULL,
  submitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
  is_valid BOOLEAN NOT NULL,
  rejection_reason VARCHAR(1000),
  idempotency_key VARCHAR(100) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_auction_bids_0 UNIQUE (auction_id, idempotency_key)
);

CREATE TABLE auction_participants (
  auction_id UUID NOT NULL,
  supplier_company_id UUID NOT NULL,
  enrolled_at TIMESTAMP WITH TIME ZONE NOT NULL,
  participant_status VARCHAR(20) NOT NULL,
  PRIMARY KEY (auction_id, supplier_company_id)
);

CREATE TABLE auctions (
  id UUID NOT NULL,
  auction_number VARCHAR(30) NOT NULL,
  rfq_id UUID NOT NULL,
  start_time TIMESTAMP WITH TIME ZONE NOT NULL,
  end_time TIMESTAMP WITH TIME ZONE NOT NULL,
  minimum_decrement NUMERIC(18,2) NOT NULL,
  currency_code VARCHAR(3) NOT NULL,
  auction_status VARCHAR(20) NOT NULL,
  remarks VARCHAR(2000),
  version BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_auctions_0 UNIQUE (auction_number),
  CONSTRAINT uq_auctions_1 UNIQUE (rfq_id)
);

CREATE TABLE auction_status_history (
  id UUID NOT NULL,
  auction_id UUID NOT NULL,
  previous_status VARCHAR(20),
  new_status VARCHAR(20) NOT NULL,
  action VARCHAR(50) NOT NULL,
  remarks VARCHAR(1000),
  changed_by UUID,
  changed_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE companies (
  id UUID NOT NULL,
  company_name VARCHAR(200) NOT NULL,
  company_role VARCHAR(20) NOT NULL,
  gst_number VARCHAR(15),
  registration_number VARCHAR(100),
  industry VARCHAR(50),
  website VARCHAR(500),
  email VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  contact_number VARCHAR(20),
  address_line_1 VARCHAR(255),
  address_line_2 VARCHAR(255),
  city VARCHAR(100),
  state_name VARCHAR(100),
  postal_code VARCHAR(20),
  country VARCHAR(100) NOT NULL,
  verification_status VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,
  email_verified BOOLEAN NOT NULL,
  last_login_at TIMESTAMP WITH TIME ZONE,
  version BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_companies_0 UNIQUE (gst_number),
  CONSTRAINT uq_companies_1 UNIQUE (registration_number),
  CONSTRAINT uq_companies_2 UNIQUE (email)
);

CREATE TABLE company_verification_history (
  id UUID NOT NULL,
  company_id UUID NOT NULL,
  previous_status VARCHAR(20),
  new_status VARCHAR(20) NOT NULL,
  action VARCHAR(30) NOT NULL,
  remarks VARCHAR(1000),
  changed_by UUID,
  changed_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE company_documents (
  id UUID NOT NULL,
  company_id UUID NOT NULL,
  document_type VARCHAR(50) NOT NULL,
  file_metadata TEXT,
  storage_key VARCHAR(1000) NOT NULL,
  document_status VARCHAR(20) NOT NULL,
  uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL,
  reviewed_by UUID,
  reviewed_at TIMESTAMP WITH TIME ZONE,
  review_remarks VARCHAR(1000),
  version BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_company_documents_0 UNIQUE (company_id, document_type)
);

CREATE TABLE notifications (
  id UUID NOT NULL,
  company_id UUID NOT NULL,
  title VARCHAR(255) NOT NULL,
  message TEXT NOT NULL,
  reference_module VARCHAR(50),
  reference_id UUID,
  is_read BOOLEAN NOT NULL,
  read_at TIMESTAMP WITH TIME ZONE,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE production_tracking (
  id UUID NOT NULL,
  purchase_order_id UUID NOT NULL,
  production_status VARCHAR(30) NOT NULL,
  expected_completion_date DATE,
  actual_completion_date DATE,
  remarks VARCHAR(2000),
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_production_tracking_0 UNIQUE (purchase_order_id)
);

CREATE TABLE supplier_feedback (
  id UUID NOT NULL,
  purchase_order_id UUID NOT NULL,
  buyer_company_id UUID NOT NULL,
  supplier_company_id UUID NOT NULL,
  overall_rating NUMERIC(3,2) NOT NULL,
  product_quality_rating SMALLINT NOT NULL,
  delivery_timeliness_rating SMALLINT NOT NULL,
  communication_rating SMALLINT NOT NULL,
  service_efficiency_rating SMALLINT NOT NULL,
  comments VARCHAR(2000),
  status VARCHAR(20) NOT NULL,
  submitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_supplier_feedback_0 UNIQUE (purchase_order_id)
);

CREATE TABLE order_status_history (
  id UUID NOT NULL,
  purchase_order_id UUID NOT NULL,
  previous_status VARCHAR(30),
  new_status VARCHAR(30) NOT NULL,
  remarks VARCHAR(1000),
  changed_by UUID,
  changed_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE po_items (
  id UUID NOT NULL,
  purchase_order_id UUID NOT NULL,
  rfq_item_id UUID NOT NULL,
  item_name VARCHAR(255) NOT NULL,
  description TEXT,
  quantity NUMERIC(15,3) NOT NULL,
  unit_price NUMERIC(18,6) NOT NULL,
  total_price NUMERIC(18,2) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_po_items_0 UNIQUE (rfq_item_id),
  CONSTRAINT uq_po_items_1 UNIQUE (purchase_order_id, rfq_item_id)
);

CREATE TABLE purchase_orders (
  advance_payment_proof BYTEA,
  advance_payment_reference VARCHAR(100),
  advance_payment_filename VARCHAR(255),
  advance_payment_content_type VARCHAR(50),
  advance_payment_status VARCHAR(16),
  advance_payment_submitted_at TIMESTAMP WITH TIME ZONE,
  advance_payment_verified_at TIMESTAMP WITH TIME ZONE,
  advance_payment_rejection_reason VARCHAR(1000),
  advance_invoice_generated_at TIMESTAMP WITH TIME ZONE,
  final_payment_proof BYTEA,
  final_payment_reference VARCHAR(100),
  final_payment_filename VARCHAR(255),
  final_payment_content_type VARCHAR(50),
  final_payment_status VARCHAR(16),
  final_payment_submitted_at TIMESTAMP WITH TIME ZONE,
  final_payment_verified_at TIMESTAMP WITH TIME ZONE,
  final_payment_rejection_reason VARCHAR(1000),
  final_invoice_generated_at TIMESTAMP WITH TIME ZONE,
  invoice_buyer_name VARCHAR(255),
  invoice_supplier_name VARCHAR(255),
  id UUID NOT NULL,
  po_number VARCHAR(30) NOT NULL,
  buyer_company_id UUID NOT NULL,
  supplier_company_id UUID NOT NULL,
  rfq_id UUID NOT NULL,
  quotation_id UUID NOT NULL,
  auction_id UUID NOT NULL,
  order_date DATE NOT NULL,
  expected_delivery_date DATE,
  delivery_address TEXT,
  total_value NUMERIC(18,2) NOT NULL,
  currency_code VARCHAR(3) NOT NULL,
  order_status VARCHAR(30) NOT NULL,
  version BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_purchase_orders_0 UNIQUE (po_number),
  CONSTRAINT uq_purchase_orders_1 UNIQUE (rfq_id),
  CONSTRAINT uq_purchase_orders_2 UNIQUE (quotation_id),
  CONSTRAINT uq_purchase_orders_3 UNIQUE (auction_id)
);

CREATE TABLE quotations (
  id UUID NOT NULL,
  quote_number VARCHAR(30) NOT NULL,
  rfq_id UUID NOT NULL,
  supplier_company_id UUID NOT NULL,
  quotation_status VARCHAR(20) NOT NULL,
  remarks VARCHAR(2000),
  version BIGINT NOT NULL,
  submitted_at TIMESTAMP WITH TIME ZONE,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_quotations_0 UNIQUE (quote_number),
  CONSTRAINT uq_quotations_1 UNIQUE (rfq_id, supplier_company_id)
);

CREATE TABLE quotation_items (
  id UUID NOT NULL,
  quotation_id UUID NOT NULL,
  rfq_item_id UUID NOT NULL,
  unit_price NUMERIC(18,2) NOT NULL,
  lead_time_days INTEGER,
  remarks VARCHAR(1000),
  PRIMARY KEY (id),
  CONSTRAINT uq_quotation_items_0 UNIQUE (quotation_id, rfq_item_id)
);

CREATE TABLE rfqs (
  id UUID NOT NULL,
  rfq_number VARCHAR(30) NOT NULL,
  buyer_company_id UUID NOT NULL,
  title VARCHAR(255) NOT NULL,
  description TEXT NOT NULL,
  industry VARCHAR(50) NOT NULL,
  currency_code VARCHAR(3) NOT NULL,
  quotation_submittion_deadline TIMESTAMP WITH TIME ZONE NOT NULL,
  expected_delivery_date DATE,
  budget_amount NUMERIC(18,2),
  delivery_location VARCHAR(500),
  terms_and_conditions TEXT,
  rfq_status VARCHAR(20) NOT NULL,
  published_at TIMESTAMP WITH TIME ZONE,
  version BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_rfqs_0 UNIQUE (rfq_number)
);

CREATE TABLE rfq_documents (
  id UUID NOT NULL,
  rfq_item_id UUID NOT NULL,
  document_type VARCHAR(30) NOT NULL,
  file_metadata TEXT,
  storage_key VARCHAR(1000) NOT NULL,
  uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE rfq_items (
  id UUID NOT NULL,
  rfq_id UUID NOT NULL,
  item_name VARCHAR(255) NOT NULL,
  description TEXT,
  quantity NUMERIC(15,3) NOT NULL,
  target_unit_price NUMERIC(18,2),
  technical_specification TEXT,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE rfq_status_history (
  id UUID NOT NULL,
  rfq_id UUID NOT NULL,
  previous_status VARCHAR(20),
  new_status VARCHAR(20) NOT NULL,
  action VARCHAR(50) NOT NULL,
  remarks VARCHAR(1000),
  changed_by UUID,
  changed_at TIMESTAMP WITH TIME ZONE NOT NULL,
  PRIMARY KEY (id)
);

CREATE INDEX ix_auction_bids_1 ON auction_bids (auction_id, is_valid, amount, submitted_at);
CREATE INDEX ix_auction_bids_2 ON auction_bids (auction_id, supplier_company_id, submitted_at);
ALTER TABLE auction_bids ADD CONSTRAINT ck_auction_bids_1 CHECK (amount > 0);
ALTER TABLE auction_bids ADD CONSTRAINT ck_auction_bids_2 CHECK ((is_valid = TRUE AND rejection_reason IS NULL) OR (is_valid = FALSE AND rejection_reason IS NOT NULL AND LENGTH(TRIM(rejection_reason)) > 0));
ALTER TABLE auction_bids ADD CONSTRAINT ck_auction_bids_3 FOREIGN KEY (auction_id, supplier_company_id) REFERENCES auction_participants (auction_id, supplier_company_id) ON DELETE RESTRICT;

CREATE INDEX ix_auction_participants_1 ON auction_participants (supplier_company_id);
ALTER TABLE auction_participants ADD CONSTRAINT ck_auction_participants_1 CHECK (participant_status IN ('ENROLLED', 'JOINED'));
ALTER TABLE auction_participants ADD CONSTRAINT ck_auction_participants_2 FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE CASCADE;
ALTER TABLE auction_participants ADD CONSTRAINT ck_auction_participants_3 FOREIGN KEY (supplier_company_id) REFERENCES companies (id) ON DELETE RESTRICT;

CREATE INDEX ix_auctions_1 ON auctions (auction_status, start_time);
CREATE INDEX ix_auctions_2 ON auctions (auction_status, end_time);
ALTER TABLE auctions ADD CONSTRAINT ck_auctions_1 CHECK (auction_status IN ('SCHEDULED', 'LIVE', 'CLOSED', 'COMPLETED', 'CANCELLED'));
ALTER TABLE auctions ADD CONSTRAINT ck_auctions_2 CHECK (end_time > start_time);
ALTER TABLE auctions ADD CONSTRAINT ck_auctions_3 CHECK (minimum_decrement > 0);
ALTER TABLE auctions ADD CONSTRAINT ck_auctions_4 CHECK (version >= 0);
ALTER TABLE auctions ADD CONSTRAINT ck_auctions_5 CHECK (LENGTH(currency_code) = 3 AND currency_code = UPPER(currency_code));
ALTER TABLE auctions ADD CONSTRAINT ck_auctions_6 FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE RESTRICT;

CREATE INDEX ix_auction_status_history_1 ON auction_status_history (auction_id, changed_at);
ALTER TABLE auction_status_history ADD CONSTRAINT ck_auction_status_history_1 CHECK (previous_status IS NULL OR previous_status IN ('SCHEDULED', 'LIVE', 'CLOSED', 'COMPLETED', 'CANCELLED'));
ALTER TABLE auction_status_history ADD CONSTRAINT ck_auction_status_history_2 CHECK (new_status IN ('SCHEDULED', 'LIVE', 'CLOSED', 'COMPLETED', 'CANCELLED'));
ALTER TABLE auction_status_history ADD CONSTRAINT ck_auction_status_history_3 CHECK (action IN ('CREATED', 'AUTO_STARTED', 'AUTO_CLOSED', 'CLOSED_SINGLE_PARTICIPANT', 'CLOSED_NO_PARTICIPANTS', 'FINALIZED', 'CANCELLED'));
ALTER TABLE auction_status_history ADD CONSTRAINT ck_auction_status_history_4 CHECK (previous_status IS NULL OR previous_status <> new_status);
ALTER TABLE auction_status_history ADD CONSTRAINT ck_auction_status_history_5 FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE CASCADE;
ALTER TABLE auction_status_history ADD CONSTRAINT ck_auction_status_history_6 FOREIGN KEY (changed_by) REFERENCES companies (id) ON DELETE RESTRICT;

CREATE INDEX ix_companies_1 ON companies (company_role, status, verification_status, industry);
ALTER TABLE companies ADD CONSTRAINT ck_companies_1 CHECK (email = LOWER(email));
ALTER TABLE companies ADD CONSTRAINT ck_companies_2 CHECK (company_role IN ('BUYER', 'SUPPLIER', 'ADMIN'));
ALTER TABLE companies ADD CONSTRAINT ck_companies_3 CHECK (industry IS NULL OR industry IN ('STEEL', 'IRON', 'ALUMINIUM', 'COPPER', 'PLASTICS', 'RUBBER', 'TEXTILES', 'CHEMICALS', 'ELECTRONICS', 'MACHINERY', 'AUTOMOTIVE', 'CONSTRUCTION_MATERIALS', 'PACKAGING'));
ALTER TABLE companies ADD CONSTRAINT ck_companies_4 CHECK (verification_status IN ('NOT_SUBMITTED', 'PENDING', 'APPROVED', 'REJECTED'));
ALTER TABLE companies ADD CONSTRAINT ck_companies_5 CHECK (status IN ('ACTIVE', 'INACTIVE'));
ALTER TABLE companies ADD CONSTRAINT ck_companies_6 CHECK (company_role <> 'SUPPLIER' OR industry IS NOT NULL);
ALTER TABLE companies ADD CONSTRAINT ck_companies_7 CHECK (company_role <> 'ADMIN' OR industry IS NULL);
ALTER TABLE companies ADD CONSTRAINT ck_companies_8 CHECK (company_role = 'ADMIN' OR (gst_number IS NOT NULL AND LENGTH(TRIM(gst_number)) > 0 AND registration_number IS NOT NULL AND LENGTH(TRIM(registration_number)) > 0));
ALTER TABLE companies ADD CONSTRAINT ck_companies_9 CHECK (version >= 0);

CREATE INDEX ix_company_verification_history_1 ON company_verification_history (company_id, changed_at);
ALTER TABLE company_verification_history ADD CONSTRAINT ck_company_verification_history_1 CHECK (previous_status IS NULL OR previous_status IN ('NOT_SUBMITTED', 'PENDING', 'APPROVED', 'REJECTED'));
ALTER TABLE company_verification_history ADD CONSTRAINT ck_company_verification_history_2 CHECK (new_status IN ('NOT_SUBMITTED', 'PENDING', 'APPROVED', 'REJECTED'));
ALTER TABLE company_verification_history ADD CONSTRAINT ck_company_verification_history_3 CHECK (action IN ('SUBMITTED', 'RESUBMITTED', 'APPROVED', 'REJECTED'));
ALTER TABLE company_verification_history ADD CONSTRAINT ck_company_verification_history_4 CHECK (previous_status IS NULL OR previous_status <> new_status);
ALTER TABLE company_verification_history ADD CONSTRAINT ck_company_verification_history_5 FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE;
ALTER TABLE company_verification_history ADD CONSTRAINT ck_company_verification_history_6 FOREIGN KEY (changed_by) REFERENCES companies (id) ON DELETE RESTRICT;

CREATE INDEX ix_company_documents_1 ON company_documents (company_id, document_status);
CREATE INDEX ix_company_documents_2 ON company_documents (reviewed_by);
ALTER TABLE company_documents ADD CONSTRAINT ck_company_documents_1 CHECK (document_type IN ('GST_CERTIFICATE', 'COMPANY_REGISTRATION', 'ADDRESS_PROOF'));
ALTER TABLE company_documents ADD CONSTRAINT ck_company_documents_2 CHECK (document_status IN ('PENDING', 'ACCEPTED', 'REJECTED'));
ALTER TABLE company_documents ADD CONSTRAINT ck_company_documents_3 CHECK (version >= 0);
ALTER TABLE company_documents ADD CONSTRAINT ck_company_documents_4 CHECK (document_status <> 'REJECTED' OR (review_remarks IS NOT NULL AND LENGTH(TRIM(review_remarks)) > 0));
ALTER TABLE company_documents ADD CONSTRAINT ck_company_documents_5 CHECK ((document_status = 'PENDING' AND reviewed_at IS NULL AND reviewed_by IS NULL) OR (document_status IN ('ACCEPTED','REJECTED') AND reviewed_at IS NOT NULL AND reviewed_by IS NOT NULL));
ALTER TABLE company_documents ADD CONSTRAINT ck_company_documents_6 FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE;
ALTER TABLE company_documents ADD CONSTRAINT ck_company_documents_7 FOREIGN KEY (reviewed_by) REFERENCES companies (id) ON DELETE RESTRICT;

CREATE INDEX ix_notifications_1 ON notifications (company_id, is_read, created_at);
ALTER TABLE notifications ADD CONSTRAINT ck_notifications_1 CHECK (reference_module IS NULL OR reference_module IN ('COMPANY', 'DOCUMENT', 'RFQ', 'QUOTATION', 'AUCTION', 'ORDER'));
ALTER TABLE notifications ADD CONSTRAINT ck_notifications_2 CHECK ((is_read = FALSE AND read_at IS NULL) OR (is_read = TRUE AND read_at IS NOT NULL));
ALTER TABLE notifications ADD CONSTRAINT ck_notifications_3 CHECK ((reference_module IS NULL AND reference_id IS NULL) OR (reference_module IS NOT NULL AND reference_id IS NOT NULL));
ALTER TABLE notifications ADD CONSTRAINT ck_notifications_4 FOREIGN KEY (company_id) REFERENCES companies (id) ON DELETE CASCADE;

ALTER TABLE production_tracking ADD CONSTRAINT ck_production_tracking_1 CHECK (production_status IN ('ORDER_ACCEPTED', 'IN_PRODUCTION', 'DISPATCHED'));
ALTER TABLE production_tracking ADD CONSTRAINT ck_production_tracking_2 CHECK (actual_completion_date IS NULL OR actual_completion_date >= CAST(created_at AS DATE));
ALTER TABLE production_tracking ADD CONSTRAINT ck_production_tracking_3 FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE CASCADE;

CREATE INDEX ix_supplier_feedback_1 ON supplier_feedback (supplier_company_id, status);
CREATE INDEX ix_supplier_feedback_2 ON supplier_feedback (buyer_company_id);
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_1 CHECK (status IN ('ACTIVE', 'INACTIVE'));
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_2 CHECK (buyer_company_id <> supplier_company_id);
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_3 CHECK (overall_rating BETWEEN 1 AND 5);
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_4 CHECK (product_quality_rating BETWEEN 1 AND 5);
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_5 CHECK (delivery_timeliness_rating BETWEEN 1 AND 5);
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_6 CHECK (communication_rating BETWEEN 1 AND 5);
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_7 CHECK (service_efficiency_rating BETWEEN 1 AND 5);
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_8 CHECK (overall_rating * 4 = product_quality_rating + delivery_timeliness_rating + communication_rating + service_efficiency_rating);
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_9 FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE RESTRICT;
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_10 FOREIGN KEY (buyer_company_id) REFERENCES companies (id) ON DELETE RESTRICT;
ALTER TABLE supplier_feedback ADD CONSTRAINT ck_supplier_feedback_11 FOREIGN KEY (supplier_company_id) REFERENCES companies (id) ON DELETE RESTRICT;

CREATE INDEX ix_order_status_history_1 ON order_status_history (purchase_order_id, changed_at);
ALTER TABLE order_status_history ADD CONSTRAINT ck_order_status_history_1 CHECK (previous_status IS NULL OR previous_status IN ('ORDER_CREATED', 'ORDER_ACCEPTED', 'ORDER_REJECTED', 'MANUFACTURING_STARTED', 'READY_FOR_DISPATCH', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'));
ALTER TABLE order_status_history ADD CONSTRAINT ck_order_status_history_2 CHECK (new_status IN ('ORDER_CREATED', 'ORDER_ACCEPTED', 'ORDER_REJECTED', 'MANUFACTURING_STARTED', 'READY_FOR_DISPATCH', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'));
ALTER TABLE order_status_history ADD CONSTRAINT ck_order_status_history_3 CHECK (previous_status IS NULL OR previous_status <> new_status);
ALTER TABLE order_status_history ADD CONSTRAINT ck_order_status_history_4 CHECK (new_status NOT IN ('ORDER_REJECTED','CANCELLED') OR (remarks IS NOT NULL AND LENGTH(TRIM(remarks)) > 0));
ALTER TABLE order_status_history ADD CONSTRAINT ck_order_status_history_5 FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE CASCADE;
ALTER TABLE order_status_history ADD CONSTRAINT ck_order_status_history_6 FOREIGN KEY (changed_by) REFERENCES companies (id) ON DELETE RESTRICT;

CREATE INDEX ix_po_items_1 ON po_items (rfq_item_id);
ALTER TABLE po_items ADD CONSTRAINT ck_po_items_1 CHECK (quantity > 0);
ALTER TABLE po_items ADD CONSTRAINT ck_po_items_2 CHECK (unit_price >= 0 AND total_price >= 0);
ALTER TABLE po_items ADD CONSTRAINT ck_po_items_3 FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id) ON DELETE CASCADE;
ALTER TABLE po_items ADD CONSTRAINT ck_po_items_4 FOREIGN KEY (rfq_item_id) REFERENCES rfq_items (id) ON DELETE RESTRICT;

CREATE INDEX ix_purchase_orders_1 ON purchase_orders (buyer_company_id, order_status);
CREATE INDEX ix_purchase_orders_2 ON purchase_orders (supplier_company_id, order_status);
CREATE INDEX ix_purchase_orders_3 ON purchase_orders (order_status, created_at);
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_1 CHECK (order_status IN ('ORDER_CREATED', 'ORDER_ACCEPTED', 'ORDER_REJECTED', 'MANUFACTURING_STARTED', 'READY_FOR_DISPATCH', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'));
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_2 CHECK (buyer_company_id <> supplier_company_id);
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_3 CHECK (total_value >= 0);
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_4 CHECK (expected_delivery_date IS NULL OR expected_delivery_date >= order_date);
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_5 CHECK (version >= 0);
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_6 CHECK (LENGTH(currency_code) = 3 AND currency_code = UPPER(currency_code));
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_7 FOREIGN KEY (buyer_company_id) REFERENCES companies (id) ON DELETE RESTRICT;
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_8 FOREIGN KEY (supplier_company_id) REFERENCES companies (id) ON DELETE RESTRICT;
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_9 FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE RESTRICT;
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_10 FOREIGN KEY (quotation_id) REFERENCES quotations (id) ON DELETE RESTRICT;
ALTER TABLE purchase_orders ADD CONSTRAINT ck_purchase_orders_11 FOREIGN KEY (auction_id) REFERENCES auctions (id) ON DELETE RESTRICT;

CREATE INDEX ix_quotations_1 ON quotations (supplier_company_id, quotation_status);
CREATE INDEX ix_quotations_2 ON quotations (rfq_id, quotation_status);
ALTER TABLE quotations ADD CONSTRAINT ck_quotations_1 CHECK (quotation_status IN ('DRAFT', 'SUBMITTED', 'WITHDRAWN', 'ACCEPTED'));
ALTER TABLE quotations ADD CONSTRAINT ck_quotations_2 CHECK (quotation_status NOT IN ('SUBMITTED','ACCEPTED') OR submitted_at IS NOT NULL);
ALTER TABLE quotations ADD CONSTRAINT ck_quotations_3 CHECK (version >= 0);
ALTER TABLE quotations ADD CONSTRAINT ck_quotations_4 FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE RESTRICT;
ALTER TABLE quotations ADD CONSTRAINT ck_quotations_5 FOREIGN KEY (supplier_company_id) REFERENCES companies (id) ON DELETE RESTRICT;

CREATE INDEX ix_quotation_items_1 ON quotation_items (rfq_item_id);
ALTER TABLE quotation_items ADD CONSTRAINT ck_quotation_items_1 CHECK (unit_price >= 0);
ALTER TABLE quotation_items ADD CONSTRAINT ck_quotation_items_2 CHECK (lead_time_days IS NULL OR lead_time_days >= 0);
ALTER TABLE quotation_items ADD CONSTRAINT ck_quotation_items_3 FOREIGN KEY (quotation_id) REFERENCES quotations (id) ON DELETE CASCADE;
ALTER TABLE quotation_items ADD CONSTRAINT ck_quotation_items_4 FOREIGN KEY (rfq_item_id) REFERENCES rfq_items (id) ON DELETE RESTRICT;

CREATE INDEX ix_rfqs_1 ON rfqs (buyer_company_id, rfq_status);
CREATE INDEX ix_rfqs_2 ON rfqs (industry, rfq_status, quotation_submittion_deadline);
ALTER TABLE rfqs ADD CONSTRAINT ck_rfqs_1 CHECK (industry IN ('STEEL', 'IRON', 'ALUMINIUM', 'COPPER', 'PLASTICS', 'RUBBER', 'TEXTILES', 'CHEMICALS', 'ELECTRONICS', 'MACHINERY', 'AUTOMOTIVE', 'CONSTRUCTION_MATERIALS', 'PACKAGING'));
ALTER TABLE rfqs ADD CONSTRAINT ck_rfqs_2 CHECK (rfq_status IN ('DRAFT', 'PUBLISHED', 'OPEN', 'CLOSED', 'CANCELLED', 'AWARDED'));
ALTER TABLE rfqs ADD CONSTRAINT ck_rfqs_3 CHECK (budget_amount IS NULL OR budget_amount >= 0);
ALTER TABLE rfqs ADD CONSTRAINT ck_rfqs_4 CHECK (quotation_submittion_deadline >= created_at);
ALTER TABLE rfqs ADD CONSTRAINT ck_rfqs_5 CHECK (version >= 0);
ALTER TABLE rfqs ADD CONSTRAINT ck_rfqs_6 CHECK (LENGTH(currency_code) = 3 AND currency_code = UPPER(currency_code));
ALTER TABLE rfqs ADD CONSTRAINT ck_rfqs_7 FOREIGN KEY (buyer_company_id) REFERENCES companies (id) ON DELETE RESTRICT;

CREATE INDEX ix_rfq_documents_1 ON rfq_documents (rfq_item_id);
ALTER TABLE rfq_documents ADD CONSTRAINT ck_rfq_documents_1 CHECK (document_type IN ('TECHNICAL_DRAWING', 'SPECIFICATION_FILE', 'TERMS_AND_CONDITIONS', 'OTHER'));
ALTER TABLE rfq_documents ADD CONSTRAINT ck_rfq_documents_2 FOREIGN KEY (rfq_item_id) REFERENCES rfq_items (id) ON DELETE CASCADE;

CREATE INDEX ix_rfq_items_1 ON rfq_items (rfq_id);
ALTER TABLE rfq_items ADD CONSTRAINT ck_rfq_items_1 CHECK (quantity > 0);
ALTER TABLE rfq_items ADD CONSTRAINT ck_rfq_items_2 CHECK (target_unit_price IS NULL OR target_unit_price >= 0);
ALTER TABLE rfq_items ADD CONSTRAINT ck_rfq_items_3 FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE CASCADE;

CREATE INDEX ix_rfq_status_history_1 ON rfq_status_history (rfq_id, changed_at);
ALTER TABLE rfq_status_history ADD CONSTRAINT ck_rfq_status_history_1 CHECK (previous_status IS NULL OR previous_status IN ('DRAFT', 'PUBLISHED', 'OPEN', 'CLOSED', 'CANCELLED', 'AWARDED'));
ALTER TABLE rfq_status_history ADD CONSTRAINT ck_rfq_status_history_2 CHECK (new_status IN ('DRAFT', 'PUBLISHED', 'OPEN', 'CLOSED', 'CANCELLED', 'AWARDED'));
ALTER TABLE rfq_status_history ADD CONSTRAINT ck_rfq_status_history_3 CHECK (action IN ('CREATED', 'PUBLISHED', 'OPENED', 'AUTO_CLOSED', 'CANCELLED', 'AWARDED'));
ALTER TABLE rfq_status_history ADD CONSTRAINT ck_rfq_status_history_4 CHECK (previous_status IS NULL OR previous_status <> new_status);
ALTER TABLE rfq_status_history ADD CONSTRAINT ck_rfq_status_history_5 FOREIGN KEY (rfq_id) REFERENCES rfqs (id) ON DELETE CASCADE;
ALTER TABLE rfq_status_history ADD CONSTRAINT ck_rfq_status_history_6 FOREIGN KEY (changed_by) REFERENCES companies (id) ON DELETE RESTRICT;

COMMIT;
