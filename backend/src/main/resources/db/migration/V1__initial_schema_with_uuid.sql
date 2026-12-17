-- =====================================================
-- V1__initial_schema_with_uuid.sql
-- Description: Complete initial schema with UUID for all IDs
-- =====================================================

-- ========== UTILITY FUNCTIONS ==========

-- Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ========== MISSIONS TABLE ==========

CREATE TABLE missions (
    -- Identity
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          reference VARCHAR(50) NOT NULL UNIQUE,

    -- Company & Creator (ALL UUID)
                          company_id UUID NOT NULL,
                          company_name VARCHAR(255),
                          created_by UUID NOT NULL,

    -- Contact
                          contact_name VARCHAR(255),
                          contact_email VARCHAR(255),
                          contact_phone VARCHAR(20),

    -- Mission details
                          title VARCHAR(255) NOT NULL,
                          description TEXT NOT NULL,
                          requirements TEXT,
                          responsibilities TEXT,
                          deliverables TEXT,

    -- Type & Mode
                          mission_type VARCHAR(50) NOT NULL,
                          work_mode VARCHAR(50) NOT NULL DEFAULT 'HYBRID',
                          status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',

    -- Location
                          location VARCHAR(255),
                          city VARCHAR(100),
                          country_code VARCHAR(3) DEFAULT 'BE',
                          remote_allowed BOOLEAN NOT NULL DEFAULT FALSE,

    -- Duration & Dates
                          start_date DATE NOT NULL,
                          end_date DATE,
                          duration_months INTEGER,
                          is_extendable BOOLEAN NOT NULL DEFAULT FALSE,

    -- Budget & Rates
                          rate_type VARCHAR(50) NOT NULL,
                          min_rate NUMERIC(10,2),
                          max_rate NUMERIC(10,2),
                          currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
                          total_budget NUMERIC(12,2),

    -- Experience
                          min_years_experience INTEGER,

    -- Statistics
                          view_count INTEGER NOT NULL DEFAULT 0,
                          application_count INTEGER NOT NULL DEFAULT 0,
                          shortlist_count INTEGER NOT NULL DEFAULT 0,
                          selected_consultant_id UUID,  -- UUID!

    -- Publication
                          published_at TIMESTAMP,
                          expires_at TIMESTAMP,
                          max_applications INTEGER DEFAULT 20,
                          is_featured BOOLEAN NOT NULL DEFAULT FALSE,

    -- Metadata
                          metadata JSONB,

    -- Audit
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_by UUID,
                          deleted_at TIMESTAMP,

    -- Constraints
                          CONSTRAINT chk_mission_status CHECK (status IN (
                                                                          'DRAFT', 'PUBLISHED', 'IN_REVIEW', 'CONSULTANT_SELECTED',
                                                                          'ACTIVE', 'COMPLETED', 'CANCELLED', 'EXPIRED'
                              )),
                          CONSTRAINT chk_mission_rate CHECK (max_rate IS NULL OR min_rate IS NULL OR max_rate >= min_rate)
);

-- Mission Skills Tables
CREATE TABLE mission_required_skills (
                                         mission_id UUID NOT NULL REFERENCES missions(id) ON DELETE CASCADE,
                                         skill VARCHAR(255) NOT NULL,
                                         PRIMARY KEY (mission_id, skill)
);

CREATE TABLE mission_preferred_skills (
                                          mission_id UUID NOT NULL REFERENCES missions(id) ON DELETE CASCADE,
                                          skill VARCHAR(255) NOT NULL,
                                          PRIMARY KEY (mission_id, skill)
);

-- Mission Indexes
CREATE INDEX idx_missions_company_id ON missions(company_id);
CREATE INDEX idx_missions_created_by ON missions(created_by);
CREATE INDEX idx_missions_status ON missions(status);
CREATE INDEX idx_missions_mission_type ON missions(mission_type);
CREATE INDEX idx_missions_work_mode ON missions(work_mode);
CREATE INDEX idx_missions_start_date ON missions(start_date);
CREATE INDEX idx_missions_created_at ON missions(created_at DESC);
CREATE INDEX idx_missions_selected_consultant ON missions(selected_consultant_id);

-- ========== MISSION APPLICATIONS TABLE ==========

CREATE TABLE mission_applications (
    -- Identity
                                      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- References
                                      mission_id UUID NOT NULL REFERENCES missions(id) ON DELETE CASCADE,
                                      consultant_id UUID NOT NULL,  -- UUID!
                                      consultant_name VARCHAR(255),
                                      consultant_email VARCHAR(255),

    -- Application
                                      status VARCHAR(50) NOT NULL DEFAULT 'SUBMITTED',
                                      cover_message TEXT NOT NULL,
                                      motivation TEXT,
                                      relevant_experience TEXT,

    -- Proposed Rate
                                      rate_type VARCHAR(50) NOT NULL,
                                      proposed_rate NUMERIC(10,2) NOT NULL,
                                      currency VARCHAR(3) NOT NULL DEFAULT 'EUR',

    -- Availability
                                      available_from TIMESTAMP,
                                      notice_period_days INTEGER,

    -- Attachments
                                      cv_url VARCHAR(1000),
                                      portfolio_url VARCHAR(1000),

    -- Review
                                      reviewed_by UUID,  -- UUID!
                                      reviewed_at TIMESTAMP,
                                      review_notes TEXT,
                                      rejection_reason TEXT,

    -- Metadata
                                      metadata JSONB,

    -- Audit
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      withdrawn_at TIMESTAMP,

    -- Constraints
                                      CONSTRAINT uk_mission_consultant UNIQUE (mission_id, consultant_id),
                                      CONSTRAINT chk_application_status CHECK (status IN (
                                                                                          'SUBMITTED', 'UNDER_REVIEW', 'SHORTLISTED', 'INTERVIEW_SCHEDULED',
                                                                                          'ACCEPTED', 'REJECTED', 'WITHDRAWN'
                                          ))
);

-- Application Indexes
CREATE INDEX idx_applications_mission_id ON mission_applications(mission_id);
CREATE INDEX idx_applications_consultant_id ON mission_applications(consultant_id);
CREATE INDEX idx_applications_status ON mission_applications(status);
CREATE INDEX idx_applications_created_at ON mission_applications(created_at DESC);

-- ========== CONTRACTS TABLE ==========

CREATE TABLE contracts (
    -- Identity
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           reference VARCHAR(100) NOT NULL UNIQUE,

    -- Relationships
                           mission_id UUID NOT NULL REFERENCES missions(id),
                           consultant_id UUID NOT NULL,  -- UUID!
                           consultant_name VARCHAR(255),
                           company_id UUID NOT NULL,
                           company_name VARCHAR(255),

    -- Details
                           title VARCHAR(255) NOT NULL,
                           description TEXT,
                           status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',

    -- Duration
                           start_date DATE NOT NULL,
                           end_date DATE NOT NULL,
                           original_end_date DATE,
                           duration_days INTEGER,
                           extension_count INTEGER NOT NULL DEFAULT 0,
                           notice_period_days INTEGER,

    -- Financial
                           rate_type VARCHAR(50) NOT NULL,
                           rate NUMERIC(10,2) NOT NULL,
                           daily_rate NUMERIC(10,2),
                           currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
                           total_contract_value NUMERIC(12,2),
                           invoiced_amount NUMERIC(12,2) DEFAULT 0,
                           paid_amount NUMERIC(12,2) DEFAULT 0,
                           payment_terms_days INTEGER DEFAULT 30,

    -- Work Details
                           work_mode VARCHAR(50),
                           location VARCHAR(255),

    -- Terms
                           terms JSONB,
                           terms_and_conditions TEXT,
                           special_conditions TEXT,
                           deliverables TEXT,

    -- Signatures
                           company_signed_at TIMESTAMP,
                           company_signed_by UUID,  -- UUID!
                           company_signatory_name VARCHAR(255),
                           consultant_signed_at TIMESTAMP,
                           is_fully_signed BOOLEAN NOT NULL DEFAULT FALSE,

    -- Performance
                           total_days_worked INTEGER DEFAULT 0,
                           total_hours_worked INTEGER DEFAULT 0,
                           completion_percentage INTEGER DEFAULT 0,

    -- Termination
                           termination_reason TEXT,
                           terminated_by UUID,  -- UUID!
                           termination_notice_date DATE,

    -- Metadata
                           metadata JSONB,

    -- Audit
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           created_by UUID,  -- UUID!
                           updated_by UUID,  -- UUID!

    -- Constraints
                           CONSTRAINT chk_contract_status CHECK (status IN (
                                                                            'DRAFT', 'PENDING_SIGNATURE', 'ACTIVE', 'ON_HOLD',
                                                                            'COMPLETED', 'TERMINATED', 'EXPIRED', 'CANCELLED'
                               ))
);

-- Contract Indexes
CREATE INDEX idx_contracts_mission_id ON contracts(mission_id);
CREATE INDEX idx_contracts_consultant_id ON contracts(consultant_id);
CREATE INDEX idx_contracts_company_id ON contracts(company_id);
CREATE INDEX idx_contracts_status ON contracts(status);
CREATE INDEX idx_contracts_start_date ON contracts(start_date);
CREATE INDEX idx_contracts_end_date ON contracts(end_date);
CREATE INDEX idx_contracts_created_at ON contracts(created_at DESC);

-- ========== TIMESHEETS TABLE ==========

CREATE TABLE timesheets (
    -- Identity
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            reference VARCHAR(100) NOT NULL UNIQUE,

    -- Relationships
                            contract_id UUID NOT NULL REFERENCES contracts(id),
                            consultant_id UUID NOT NULL,  -- UUID!

    -- Period
                            period_start DATE NOT NULL,
                            period_end DATE NOT NULL,
                            month INTEGER,
                            year INTEGER,

    -- Status
                            status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',

    -- Tracking
                            total_hours NUMERIC(7,2) NOT NULL DEFAULT 0,
                            total_days NUMERIC(7,2) NOT NULL DEFAULT 0,
                            overtime_hours NUMERIC(7,2) DEFAULT 0,

    -- Approval
                            submitted_at TIMESTAMP,
                            approved_at TIMESTAMP,
                            approved_by UUID,  -- UUID!
                            approver_name VARCHAR(255),
                            rejected_at TIMESTAMP,
                            rejected_by UUID,  -- UUID!
                            rejection_reason TEXT,

    -- Notes
                            notes TEXT,
                            approval_notes TEXT,

    -- Metadata
                            metadata JSONB,

    -- Audit
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraints
                            CONSTRAINT uk_contract_period UNIQUE (contract_id, period_start, period_end),
                            CONSTRAINT chk_timesheet_status CHECK (status IN (
                                                                              'DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED', 'PAID'
                                ))
);

-- Timesheet Indexes
CREATE INDEX idx_timesheets_contract_id ON timesheets(contract_id);
CREATE INDEX idx_timesheets_consultant_id ON timesheets(consultant_id);
CREATE INDEX idx_timesheets_status ON timesheets(status);
CREATE INDEX idx_timesheets_period_start ON timesheets(period_start);
CREATE INDEX idx_timesheets_created_at ON timesheets(created_at DESC);

-- ========== TIMESHEET ENTRIES TABLE ==========

CREATE TABLE timesheet_entries (
    -- Identity
                                   id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Relationship
                                   timesheet_id UUID NOT NULL REFERENCES timesheets(id) ON DELETE CASCADE,

    -- Work Details
                                   work_date DATE NOT NULL,
                                   hours_worked NUMERIC(4,2) NOT NULL,
                                   days_worked NUMERIC(3,2) DEFAULT 0,
                                   description TEXT,
                                   task VARCHAR(255),
                                   project VARCHAR(100),

    -- Flags
                                   is_overtime BOOLEAN NOT NULL DEFAULT FALSE,
                                   is_billable BOOLEAN NOT NULL DEFAULT TRUE,

    -- Audit
                                   created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraints
                                   CONSTRAINT chk_hours_worked CHECK (hours_worked >= 0 AND hours_worked <= 24),
                                   CONSTRAINT chk_days_worked CHECK (days_worked >= 0 AND days_worked <= 1)
);

-- Timesheet Entry Indexes
CREATE INDEX idx_timesheet_entries_timesheet_id ON timesheet_entries(timesheet_id);
CREATE INDEX idx_timesheet_entries_work_date ON timesheet_entries(work_date);

-- ========== INVOICES TABLE ==========

CREATE TABLE invoices (
    -- Identity
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          invoice_number VARCHAR(100) NOT NULL UNIQUE,

    -- Relationships
                          contract_id UUID NOT NULL REFERENCES contracts(id),
                          timesheet_id UUID REFERENCES timesheets(id),
                          consultant_id UUID NOT NULL,  -- UUID!
                          consultant_name VARCHAR(255),
                          company_id UUID NOT NULL,
                          company_name VARCHAR(255),

    -- Dates
                          invoice_date DATE NOT NULL,
                          due_date DATE NOT NULL,
                          period_start DATE,
                          period_end DATE,

    -- Status
                          status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',

    -- Amounts
                          subtotal NUMERIC(12,2) NOT NULL DEFAULT 0,
                          tax_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
                          tax_rate NUMERIC(5,2) NOT NULL DEFAULT 21.00,
                          total_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
                          paid_amount NUMERIC(12,2) DEFAULT 0,
                          currency VARCHAR(3) NOT NULL DEFAULT 'EUR',

    -- Billing Details
                          consultant_address TEXT,
                          consultant_vat_number VARCHAR(50),
                          company_address TEXT,
                          company_vat_number VARCHAR(50),

    -- Payment
                          payment_method VARCHAR(50),
                          payment_reference VARCHAR(100),
                          paid_at TIMESTAMP,

    -- Notes
                          notes TEXT,
                          terms TEXT,

    -- Delivery
                          sent_at TIMESTAMP,
                          sent_to_email VARCHAR(255),
                          pdf_url VARCHAR(1000),

    -- Metadata
                          metadata JSONB,

    -- Audit
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          created_by UUID,  -- UUID!

    -- Constraints
                          CONSTRAINT chk_invoice_status CHECK (status IN (
                                                                          'DRAFT', 'SENT', 'PAID', 'OVERDUE', 'CANCELLED'
                              ))
);

-- Invoice Indexes
CREATE INDEX idx_invoices_contract_id ON invoices(contract_id);
CREATE INDEX idx_invoices_timesheet_id ON invoices(timesheet_id);
CREATE INDEX idx_invoices_consultant_id ON invoices(consultant_id);
CREATE INDEX idx_invoices_company_id ON invoices(company_id);
CREATE INDEX idx_invoices_status ON invoices(status);
CREATE INDEX idx_invoices_invoice_number ON invoices(invoice_number);
CREATE INDEX idx_invoices_invoice_date ON invoices(invoice_date);
CREATE INDEX idx_invoices_due_date ON invoices(due_date);

-- ========== INVOICE LINE ITEMS TABLE ==========

CREATE TABLE invoice_line_items (
    -- Identity
                                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Relationship
                                    invoice_id UUID NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,

    -- Details
                                    line_number INTEGER NOT NULL,
                                    description VARCHAR(500) NOT NULL,
                                    quantity NUMERIC(10,2) NOT NULL,
                                    unit VARCHAR(20) NOT NULL,
                                    unit_price NUMERIC(10,2) NOT NULL,
                                    total_price NUMERIC(12,2) NOT NULL,

    -- Audit
                                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraints
                                    CONSTRAINT chk_quantity CHECK (quantity >= 0.01),
                                    CONSTRAINT chk_unit_price CHECK (unit_price >= 0.01),
                                    CONSTRAINT chk_total_price CHECK (total_price >= 0.01)
);

-- Invoice Line Item Indexes
CREATE INDEX idx_invoice_line_items_invoice_id ON invoice_line_items(invoice_id);

-- ========== CONSULTANT RATINGS TABLE ==========

CREATE TABLE consultant_ratings (
    -- Identity
                                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Foreign Keys (ALL UUID!)
                                    consultant_id UUID NOT NULL,
                                    client_id UUID NOT NULL,
                                    mission_id UUID NOT NULL REFERENCES missions(id),

    -- Ratings (1-5)
                                    overall_rating NUMERIC(3,2) NOT NULL,
                                    communication_score NUMERIC(3,2),
                                    professionalism_score NUMERIC(3,2),
                                    expertise_score NUMERIC(3,2),
                                    timeliness_score NUMERIC(3,2),

    -- Content
                                    title VARCHAR(200),
                                    detailed_comment TEXT,
                                    positive_aspects TEXT,
                                    negative_aspects TEXT,

    -- Recommendations
                                    would_recommend BOOLEAN,
                                    would_hire_again BOOLEAN,

    -- Moderation
                                    moderation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                                    is_published BOOLEAN NOT NULL DEFAULT FALSE,
                                    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
                                    is_featured BOOLEAN NOT NULL DEFAULT FALSE,
                                    moderated_by UUID,  -- UUID!
                                    moderated_at TIMESTAMP,
                                    moderation_notes VARCHAR(500),

    -- Responses
                                    consultant_response TEXT,
                                    consultant_responded_at TIMESTAMP,
                                    admin_response TEXT,

    -- Engagement
                                    helpful_votes INTEGER NOT NULL DEFAULT 0,
                                    total_votes INTEGER NOT NULL DEFAULT 0,
                                    reported_count INTEGER NOT NULL DEFAULT 0,

    -- Quality
                                    quality_score NUMERIC(5,2),

    -- Audit
                                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraints
                                    CONSTRAINT unique_client_mission UNIQUE (client_id, mission_id),
                                    CONSTRAINT chk_overall_rating CHECK (overall_rating >= 1.0 AND overall_rating <= 5.0),
                                    CONSTRAINT chk_communication CHECK (communication_score IS NULL OR (communication_score >= 1.0 AND communication_score <= 5.0)),
                                    CONSTRAINT chk_professionalism CHECK (professionalism_score IS NULL OR (professionalism_score >= 1.0 AND professionalism_score <= 5.0)),
                                    CONSTRAINT chk_expertise CHECK (expertise_score IS NULL OR (expertise_score >= 1.0 AND expertise_score <= 5.0)),
                                    CONSTRAINT chk_timeliness CHECK (timeliness_score IS NULL OR (timeliness_score >= 1.0 AND timeliness_score <= 5.0)),
                                    CONSTRAINT chk_votes CHECK (helpful_votes >= 0 AND helpful_votes <= total_votes),
                                    CONSTRAINT chk_moderation_status CHECK (moderation_status IN (
                                                                                                  'PENDING', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'FLAGGED'
                                        ))
);

-- Rating Indexes
CREATE INDEX idx_consultant_ratings_consultant_id ON consultant_ratings(consultant_id);
CREATE INDEX idx_consultant_ratings_client_id ON consultant_ratings(client_id);
CREATE INDEX idx_consultant_ratings_mission_id ON consultant_ratings(mission_id);
CREATE INDEX idx_consultant_ratings_published ON consultant_ratings(is_published);
CREATE INDEX idx_consultant_ratings_status ON consultant_ratings(moderation_status);
CREATE INDEX idx_consultant_ratings_created ON consultant_ratings(created_at DESC);

-- ========== TRIGGERS ==========

-- Updated_at triggers for all tables
CREATE TRIGGER update_missions_updated_at
    BEFORE UPDATE ON missions
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_applications_updated_at
    BEFORE UPDATE ON mission_applications
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_contracts_updated_at
    BEFORE UPDATE ON contracts
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_timesheets_updated_at
    BEFORE UPDATE ON timesheets
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_timesheet_entries_updated_at
    BEFORE UPDATE ON timesheet_entries
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_invoices_updated_at
    BEFORE UPDATE ON invoices
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_invoice_line_items_updated_at
    BEFORE UPDATE ON invoice_line_items
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_consultant_ratings_updated_at
    BEFORE UPDATE ON consultant_ratings
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

-- ========== COMMENTS ==========

COMMENT ON TABLE missions IS 'Consulting missions posted by companies';
COMMENT ON TABLE mission_applications IS 'Consultant applications to missions';
COMMENT ON TABLE contracts IS 'Contracts between companies and consultants';
COMMENT ON TABLE timesheets IS 'Consultant timesheets for contracts';
COMMENT ON TABLE timesheet_entries IS 'Individual timesheet entries';
COMMENT ON TABLE invoices IS 'Invoices for consulting services';
COMMENT ON TABLE invoice_line_items IS 'Individual invoice line items';
COMMENT ON TABLE consultant_ratings IS 'Client ratings for consultants after mission completion';