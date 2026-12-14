-- PostgreSQL 14+. Monetary amounts are integer minor units. All instants use timestamptz.
BEGIN;

CREATE TYPE product_kind AS ENUM ('HOTEL', 'FLIGHT', 'TRAIN');
CREATE TYPE item_state AS ENUM (
    'HELD', 'EXPIRED', 'ISSUING', 'CONFIRMED', 'ISSUE_FAILED', 'CANCEL_REQUESTED', 'CANCELLED', 'COMPLETED'
);
CREATE DOMAIN currency_code AS text CHECK (VALUE ~ '^[A-Z]{3}$');

CREATE TABLE users (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    email text NOT NULL,
    full_name text NOT NULL,
    phone text,
    avatar_url text,
    role text NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','PARTNER','ADMIN','SUPPORT')),
    status text NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','SUSPENDED','DELETED')),
    deleted_at timestamptz
);

CREATE UNIQUE INDEX users_email ON users (lower(btrim(email)));

CREATE TABLE user_identities (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    provider text NOT NULL CHECK (provider IN ('EMAIL','GOOGLE','APPLE')),
    provider_uid text NOT NULL,
    UNIQUE (provider, provider_uid)
);

CREATE TABLE user_sessions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    device_name text NOT NULL,
    refresh_token_hash text NOT NULL UNIQUE,
    push_token text,
    last_seen_at timestamptz NOT NULL DEFAULT now(),
    expires_at timestamptz NOT NULL,
    revoked_at timestamptz
);

CREATE INDEX active_devices ON user_sessions (user_id) WHERE revoked_at IS NULL;
CREATE VIEW active_sessions AS
    SELECT s.* FROM user_sessions s JOIN users u ON s.user_id = u.id
    WHERE s.revoked_at IS NULL AND s.expires_at > now() AND u.status = 'ACTIVE' AND u.deleted_at IS NULL;

CREATE TABLE user_preferences (
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid PRIMARY KEY REFERENCES users ON DELETE CASCADE,
    notify_trip boolean NOT NULL DEFAULT true,
    notify_promo boolean NOT NULL DEFAULT false,
    reduce_motion boolean NOT NULL DEFAULT false
);

CREATE TABLE saved_travelers (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    full_name text NOT NULL,
    birth_date date NOT NULL,
    id_type text NOT NULL,
    id_number_enc bytea NOT NULL
);

CREATE TABLE suppliers (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    name text NOT NULL,
    adapter_key text NOT NULL UNIQUE,
    active boolean NOT NULL DEFAULT false
);

CREATE TABLE partners (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    legal_name text NOT NULL,
    bank_account_enc bytea NOT NULL,
    commission_bps integer NOT NULL CHECK (commission_bps BETWEEN 0 AND 10000),
    status text NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE partner_users (
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    partner_id uuid NOT NULL REFERENCES partners,
    user_id uuid NOT NULL REFERENCES users,
    role text NOT NULL,
    PRIMARY KEY (partner_id, user_id)
);

CREATE TABLE locations (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    parent_id uuid REFERENCES locations,
    type text NOT NULL,
    name text NOT NULL,
    timezone text NOT NULL,
    CHECK (parent_id <> id)
);

CREATE TABLE properties (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    partner_id uuid REFERENCES partners,
    supplier_id uuid REFERENCES suppliers,
    location_id uuid NOT NULL REFERENCES locations,
    name text NOT NULL,
    type text NOT NULL,
    star integer CHECK (star BETWEEN 1 AND 5),
    lat numeric(9,6) NOT NULL CHECK (lat BETWEEN -90 AND 90),
    lng numeric(9,6) NOT NULL CHECK (lng BETWEEN -180 AND 180),
    rating_avg numeric(4,2) CHECK (rating_avg BETWEEN 1 AND 10),
    status text NOT NULL DEFAULT 'PENDING',
    CHECK (num_nonnulls(partner_id, supplier_id) = 1)
);

CREATE INDEX property_search ON properties (location_id, status);
CREATE INDEX property_map ON properties USING gist (point(lng::double precision, lat::double precision));

CREATE TABLE property_photos (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    property_id uuid NOT NULL REFERENCES properties ON DELETE CASCADE,
    url text NOT NULL,
    alt_text text NOT NULL,
    sort integer NOT NULL DEFAULT 0
);

CREATE TABLE amenities (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    name text NOT NULL UNIQUE,
    icon text NOT NULL
);

CREATE TABLE property_amenities (
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    property_id uuid NOT NULL REFERENCES properties ON DELETE CASCADE,
    amenity_id uuid NOT NULL REFERENCES amenities,
    PRIMARY KEY (property_id, amenity_id)
);

CREATE TABLE room_types (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    property_id uuid NOT NULL REFERENCES properties,
    name text NOT NULL,
    max_guests integer NOT NULL CHECK (max_guests > 0),
    bed_type text NOT NULL,
    UNIQUE (id, property_id)
);

CREATE TABLE rate_plans (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    room_type_id uuid NOT NULL REFERENCES room_types,
    name text NOT NULL,
    breakfast boolean NOT NULL,
    cancel_policy jsonb NOT NULL,
    UNIQUE (id, room_type_id)
);

CREATE TABLE room_inventory (
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    room_type_id uuid NOT NULL REFERENCES room_types,
    stay_date date NOT NULL,
    total integer NOT NULL CHECK (total >= 0),
    held integer NOT NULL DEFAULT 0,
    booked integer NOT NULL DEFAULT 0,
    PRIMARY KEY (room_type_id, stay_date),
    CHECK (held >= 0 AND booked >= 0 AND held + booked <= total)
);

CREATE TABLE room_rates (
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    rate_plan_id uuid NOT NULL REFERENCES rate_plans,
    stay_date date NOT NULL,
    price bigint NOT NULL CHECK (price >= 0),
    currency currency_code NOT NULL DEFAULT 'IDR',
    closed boolean NOT NULL DEFAULT false,
    PRIMARY KEY (rate_plan_id, stay_date)
);

CREATE TABLE orders (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    order_code text NOT NULL UNIQUE,
    user_id uuid NOT NULL REFERENCES users,
    contact_email text NOT NULL,
    contact_phone text NOT NULL,
    total bigint NOT NULL CHECK (total >= 0),
    currency currency_code NOT NULL DEFAULT 'IDR',
    status text NOT NULL,
    pay_before timestamptz NOT NULL,
    idempotency_key text NOT NULL,
    UNIQUE (user_id, idempotency_key),
    UNIQUE (id, user_id)
);

CREATE INDEX order_history ON orders (user_id, created_at DESC);

CREATE TABLE point_ledger (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid NOT NULL REFERENCES users,
    order_id uuid,
    points integer NOT NULL,
    reason text NOT NULL,
    FOREIGN KEY (order_id, user_id) REFERENCES orders (id, user_id)
);

CREATE TABLE wishlists (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    name text NOT NULL,
    UNIQUE (user_id, name)
);

CREATE TABLE wishlist_items (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    wishlist_id uuid NOT NULL REFERENCES wishlists ON DELETE CASCADE,
    property_id uuid REFERENCES properties,
    location_id uuid REFERENCES locations,
    CHECK (num_nonnulls(property_id, location_id) = 1),
    UNIQUE (wishlist_id, property_id),
    UNIQUE (wishlist_id, location_id)
);

CREATE TABLE price_alerts (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    product_type product_kind NOT NULL,
    criteria jsonb NOT NULL,
    target_price bigint NOT NULL CHECK (target_price > 0),
    currency currency_code NOT NULL DEFAULT 'IDR',
    active boolean NOT NULL DEFAULT true
);

CREATE TABLE notifications (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid NOT NULL REFERENCES users ON DELETE CASCADE,
    type text NOT NULL,
    title text NOT NULL,
    read_at timestamptz
);

CREATE TABLE support_tickets (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    user_id uuid NOT NULL REFERENCES users,
    order_id uuid,
    subject text NOT NULL,
    status text NOT NULL DEFAULT 'OPEN',
    FOREIGN KEY (order_id, user_id) REFERENCES orders (id, user_id)
);

CREATE TABLE support_messages (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    ticket_id uuid NOT NULL REFERENCES support_tickets,
    sender_id uuid NOT NULL REFERENCES users,
    body text NOT NULL
);

CREATE TABLE booking_items (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    order_id uuid NOT NULL REFERENCES orders,
    supplier_id uuid REFERENCES suppliers,
    product_type product_kind NOT NULL,
    base_price bigint NOT NULL CHECK (base_price >= 0),
    tax_fee bigint NOT NULL CHECK (tax_fee >= 0),
    policy_snapshot jsonb NOT NULL,
    supplier_ref text,
    status item_state NOT NULL DEFAULT 'HELD',
    CHECK (product_type = 'HOTEL' OR supplier_id IS NOT NULL)
);

CREATE INDEX issuance_queue ON booking_items (status);
CREATE INDEX items_in_order ON booking_items (order_id);

CREATE TABLE stay_bookings (
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid PRIMARY KEY REFERENCES booking_items,
    property_id uuid NOT NULL REFERENCES properties,
    room_type_id uuid,
    rate_plan_id uuid,
    check_in date NOT NULL,
    check_out date NOT NULL,
    rooms integer NOT NULL,
    nightly_prices jsonb NOT NULL,
    CHECK (check_out > check_in AND rooms > 0),
    CHECK ((room_type_id IS NULL) = (rate_plan_id IS NULL)),
    FOREIGN KEY (room_type_id, property_id) REFERENCES room_types (id, property_id),
    FOREIGN KEY (rate_plan_id, room_type_id) REFERENCES rate_plans (id, room_type_id)
);

CREATE TABLE booking_travelers (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid NOT NULL REFERENCES booking_items,
    full_name text NOT NULL,
    traveler_type text NOT NULL,
    id_number_enc bytea,
    UNIQUE (id, booking_item_id)
);

CREATE TABLE inventory_holds (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid NOT NULL REFERENCES booking_items,
    supplier_hold_ref text,
    expires_at timestamptz NOT NULL,
    released_at timestamptz,
    confirmed_at timestamptz,
    CHECK (confirmed_at IS NULL OR released_at IS NOT NULL)
);

CREATE INDEX expired_holds ON inventory_holds (expires_at) WHERE released_at IS NULL;
CREATE UNIQUE INDEX one_active_hold ON inventory_holds (booking_item_id) WHERE released_at IS NULL;

CREATE TABLE status_history (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid NOT NULL REFERENCES booking_items,
    from_status item_state,
    to_status item_state NOT NULL,
    reason text
);

CREATE TABLE carriers (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    code text NOT NULL UNIQUE,
    name text NOT NULL,
    mode product_kind NOT NULL CHECK (mode <> 'HOTEL')
);

CREATE TABLE stations (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    location_id uuid NOT NULL REFERENCES locations,
    code text NOT NULL,
    name text NOT NULL,
    type text NOT NULL,
    UNIQUE (type, code)
);

CREATE TABLE transport_bookings (
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid PRIMARY KEY REFERENCES booking_items,
    mode product_kind NOT NULL CHECK (mode <> 'HOTEL'),
    trip_type text NOT NULL CHECK (trip_type IN ('ONE_WAY','ROUND_TRIP')),
    pnr text
);

CREATE TABLE transport_segments (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid NOT NULL REFERENCES transport_bookings,
    carrier_id uuid NOT NULL REFERENCES carriers,
    origin_id uuid NOT NULL REFERENCES stations,
    destination_id uuid NOT NULL REFERENCES stations,
    leg_no integer NOT NULL CHECK (leg_no > 0),
    service_no text NOT NULL,
    cabin_class text NOT NULL,
    depart_at timestamptz NOT NULL,
    arrive_at timestamptz NOT NULL,
    CHECK (origin_id <> destination_id AND arrive_at > depart_at),
    UNIQUE (id, booking_item_id)
);

CREATE TABLE travel_tickets (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid NOT NULL REFERENCES transport_bookings,
    segment_id uuid NOT NULL,
    traveler_id uuid NOT NULL,
    ticket_no text NOT NULL,
    seat_no text,
    FOREIGN KEY (segment_id, booking_item_id) REFERENCES transport_segments (id, booking_item_id),
    FOREIGN KEY (traveler_id, booking_item_id) REFERENCES booking_travelers (id, booking_item_id),
    UNIQUE (segment_id, traveler_id),
    UNIQUE (segment_id, seat_no)
);

CREATE TABLE payments (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    order_id uuid NOT NULL REFERENCES orders,
    gateway text NOT NULL,
    gateway_ref text UNIQUE,
    idempotency_key text NOT NULL UNIQUE,
    method text NOT NULL,
    amount bigint NOT NULL CHECK (amount > 0),
    refund_reserved bigint NOT NULL DEFAULT 0 CHECK (refund_reserved BETWEEN 0 AND amount),
    status text NOT NULL,
    paid_at timestamptz
);

CREATE TABLE payment_events (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    payment_id uuid NOT NULL REFERENCES payments,
    event_key text NOT NULL UNIQUE,
    payload jsonb NOT NULL,
    processed_at timestamptz
);

CREATE TABLE cancellations (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid NOT NULL REFERENCES booking_items,
    requested_by uuid NOT NULL REFERENCES users,
    reason text NOT NULL,
    cancel_fee bigint NOT NULL CHECK (cancel_fee >= 0),
    idempotency_key text NOT NULL UNIQUE,
    status text NOT NULL
);

CREATE TABLE refunds (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    payment_id uuid NOT NULL REFERENCES payments,
    cancellation_id uuid REFERENCES cancellations,
    amount bigint NOT NULL CHECK (amount > 0),
    channel text NOT NULL,
    idempotency_key text NOT NULL UNIQUE,
    status text NOT NULL CHECK (status IN ('PENDING','PROCESSING','SUCCEEDED','FAILED','CANCELLED'))
);

CREATE INDEX payment_refunds ON refunds (payment_id);

CREATE TABLE promos (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    code text NOT NULL UNIQUE,
    type text NOT NULL,
    value bigint NOT NULL CHECK (value > 0),
    min_order bigint NOT NULL CHECK (min_order >= 0),
    quota integer NOT NULL CHECK (quota >= 0),
    ends_at timestamptz NOT NULL
);

CREATE TABLE promo_redemptions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    promo_id uuid NOT NULL REFERENCES promos,
    order_id uuid NOT NULL,
    user_id uuid NOT NULL REFERENCES users,
    discount bigint NOT NULL CHECK (discount >= 0),
    UNIQUE (promo_id, order_id),
    FOREIGN KEY (order_id, user_id) REFERENCES orders (id, user_id)
);

CREATE TABLE payouts (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    partner_id uuid NOT NULL REFERENCES partners,
    net_amount bigint NOT NULL CHECK (net_amount >= 0),
    status text NOT NULL,
    paid_at timestamptz
);

CREATE TABLE payout_items (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    payout_id uuid NOT NULL REFERENCES payouts,
    booking_item_id uuid NOT NULL UNIQUE REFERENCES booking_items,
    gross bigint NOT NULL CHECK (gross >= 0),
    commission bigint NOT NULL CHECK (commission BETWEEN 0 AND gross)
);

CREATE TABLE reviews (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    booking_item_id uuid NOT NULL UNIQUE REFERENCES stay_bookings,
    user_id uuid NOT NULL REFERENCES users,
    property_id uuid NOT NULL REFERENCES properties,
    score integer NOT NULL CHECK (score BETWEEN 1 AND 10),
    body text NOT NULL,
    status text NOT NULL DEFAULT 'PENDING',
    photo_urls jsonb NOT NULL DEFAULT '[]'::jsonb
);

CREATE TABLE audit_logs (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    actor_id uuid REFERENCES users,
    action text NOT NULL,
    entity text NOT NULL,
    entity_id uuid NOT NULL,
    "before" jsonb,
    "after" jsonb
);

CREATE TABLE outbox_events (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    topic text NOT NULL,
    payload jsonb NOT NULL,
    sent_at timestamptz
);

CREATE INDEX unsent_events ON outbox_events (created_at) WHERE sent_at IS NULL;

CREATE FUNCTION set_updated_at() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    NEW.updated_at := clock_timestamp();
    RETURN NEW;
END $$;

DO $$
DECLARE
    relation text;
BEGIN
    FOREACH relation IN ARRAY ARRAY[
        'users', 'user_identities', 'user_sessions', 'user_preferences',
        'saved_travelers', 'suppliers', 'partners', 'partner_users',
        'locations', 'properties', 'property_photos', 'amenities',
        'property_amenities', 'room_types', 'rate_plans', 'room_inventory',
        'room_rates', 'orders', 'point_ledger', 'wishlists',
        'wishlist_items', 'price_alerts', 'notifications', 'support_tickets',
        'support_messages', 'booking_items', 'stay_bookings', 'booking_travelers',
        'inventory_holds', 'status_history', 'carriers', 'stations',
        'transport_bookings', 'transport_segments', 'travel_tickets', 'payments',
        'payment_events', 'cancellations', 'refunds', 'promos',
        'promo_redemptions', 'payouts', 'payout_items', 'reviews',
        'audit_logs', 'outbox_events'
    ] LOOP
        EXECUTE format('CREATE TRIGGER touch BEFORE UPDATE ON %I FOR EACH ROW EXECUTE FUNCTION set_updated_at()', relation);
    END LOOP;
END $$;

-- The item and its subtype are inserted as separate statements in the same transaction.
CREATE FUNCTION require_item_detail() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    item_id uuid;
    valid boolean;
BEGIN
    IF TG_TABLE_NAME = 'booking_items' THEN
        item_id := NEW.id;
    ELSIF TG_OP = 'DELETE' THEN
        item_id := OLD.booking_item_id;
    ELSE
        IF TG_OP = 'UPDATE' AND OLD.booking_item_id <> NEW.booking_item_id THEN
            RAISE EXCEPTION 'Cannot transfer a booking detail to another item';
        END IF;
        item_id := NEW.booking_item_id;
    END IF;

    SELECT CASE WHEN b.product_type = 'HOTEL' THEN
        s.booking_item_id IS NOT NULL AND t.booking_item_id IS NULL
        AND p.supplier_id IS NOT DISTINCT FROM b.supplier_id
        AND (s.room_type_id IS NULL) = (b.supplier_id IS NOT NULL)
    ELSE
        t.mode = b.product_type AND s.booking_item_id IS NULL
    END INTO valid
    FROM booking_items b
    LEFT JOIN stay_bookings s ON s.booking_item_id = b.id
    LEFT JOIN properties p ON p.id = s.property_id
    LEFT JOIN transport_bookings t ON t.booking_item_id = b.id
    WHERE b.id = item_id;
    IF FOUND AND valid IS NOT TRUE THEN
        RAISE EXCEPTION 'Missing or mismatched detail for item %', item_id;
    END IF;
    RETURN NULL;
END $$;

CREATE CONSTRAINT TRIGGER item_detail AFTER INSERT OR UPDATE ON booking_items
    DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION require_item_detail();
CREATE CONSTRAINT TRIGGER stay_detail AFTER INSERT OR UPDATE OR DELETE ON stay_bookings
    DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION require_item_detail();
CREATE CONSTRAINT TRIGGER transport_detail AFTER INSERT OR UPDATE OR DELETE ON transport_bookings
    DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION require_item_detail();

CREATE FUNCTION check_completed_stay() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    owner_id uuid;
    hotel_id uuid;
    partner uuid;
BEGIN
    SELECT o.user_id, s.property_id, p.partner_id INTO STRICT owner_id, hotel_id, partner
    FROM booking_items b JOIN orders o ON o.id = b.order_id
    JOIN stay_bookings s ON s.booking_item_id = b.id
    JOIN properties p ON p.id = s.property_id
    WHERE b.id = NEW.booking_item_id AND b.status = 'COMPLETED' FOR SHARE OF b;
    IF TG_TABLE_NAME = 'reviews' THEN
        IF NEW.user_id <> owner_id OR NEW.property_id <> hotel_id THEN
            RAISE EXCEPTION 'Review must match the guest and property of the completed stay';
        END IF;
    ELSIF NOT EXISTS (SELECT FROM payouts WHERE id = NEW.payout_id AND partner_id = partner) THEN
        RAISE EXCEPTION 'Payout partner does not own the completed stay';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER verified_guest BEFORE INSERT OR UPDATE ON reviews
    FOR EACH ROW EXECUTE FUNCTION check_completed_stay();
CREATE TRIGGER completed_payout BEFORE INSERT OR UPDATE ON payout_items
    FOR EACH ROW EXECUTE FUNCTION check_completed_stay();

CREATE FUNCTION protect_stay_allocation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF (OLD.booking_item_id, OLD.room_type_id, OLD.rate_plan_id, OLD.check_in, OLD.check_out, OLD.rooms)
       IS DISTINCT FROM
       (NEW.booking_item_id, NEW.room_type_id, NEW.rate_plan_id, NEW.check_in, NEW.check_out, NEW.rooms)
       AND EXISTS (
           SELECT FROM inventory_holds WHERE booking_item_id = OLD.booking_item_id
             AND (released_at IS NULL OR confirmed_at IS NOT NULL)
       ) THEN
        RAISE EXCEPTION 'Cannot edit dates or room quantities for allocated inventory';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER protect_allocated_inventory BEFORE UPDATE ON stay_bookings
    FOR EACH ROW EXECUTE FUNCTION protect_stay_allocation();

-- Lock in date order so two overlapping ranges cannot reserve the last room twice.
CREATE FUNCTION hold_stay(item uuid) RETURNS uuid LANGUAGE plpgsql AS $$
DECLARE
    stay stay_bookings%ROWTYPE;
    deadline timestamptz;
    hold_id uuid;
    affected integer;
BEGIN
    SELECT * INTO STRICT stay FROM stay_bookings
    WHERE booking_item_id = item AND room_type_id IS NOT NULL FOR UPDATE;
    SELECT o.pay_before INTO STRICT deadline FROM orders o JOIN booking_items b ON o.id = b.order_id
    WHERE b.id = item AND b.status = 'HELD' AND o.pay_before > clock_timestamp() FOR UPDATE OF b;
    SELECT id INTO hold_id FROM inventory_holds WHERE booking_item_id = item AND released_at IS NULL;
    IF FOUND THEN RETURN hold_id; END IF;

    PERFORM 1 FROM room_inventory
    WHERE room_type_id = stay.room_type_id AND stay_date >= stay.check_in AND stay_date < stay.check_out
    ORDER BY stay_date FOR UPDATE;
    UPDATE room_inventory ri SET held = held + stay.rooms
    FROM room_rates rr
    WHERE ri.room_type_id = stay.room_type_id AND ri.stay_date >= stay.check_in AND ri.stay_date < stay.check_out
      AND ri.total - ri.held - ri.booked >= stay.rooms
      AND rr.rate_plan_id = stay.rate_plan_id AND rr.stay_date = ri.stay_date AND NOT rr.closed;
    GET DIAGNOSTICS affected = ROW_COUNT;
    IF affected <> stay.check_out - stay.check_in THEN
        RAISE EXCEPTION 'Room unavailable for one or more nights';
    END IF;
    INSERT INTO inventory_holds(booking_item_id, expires_at) VALUES (item, deadline) RETURNING id INTO hold_id;
    RETURN hold_id;
END $$;

-- Payment confirmation and expiry compete for the same locks. A retry cannot release another reservation.
CREATE FUNCTION finish_stay_hold(item uuid, confirm_booking boolean) RETURNS boolean LANGUAGE plpgsql AS $$
DECLARE
    stay stay_bookings%ROWTYPE;
    active inventory_holds%ROWTYPE;
    affected integer;
BEGIN
    SELECT * INTO STRICT stay FROM stay_bookings
    WHERE booking_item_id = item AND room_type_id IS NOT NULL FOR UPDATE;
    PERFORM 1 FROM booking_items WHERE id = item FOR UPDATE;
    SELECT * INTO active FROM inventory_holds WHERE booking_item_id = item AND released_at IS NULL FOR UPDATE;
    IF NOT FOUND THEN RETURN false; END IF;
    IF confirm_booking AND active.expires_at <= clock_timestamp() THEN
        RAISE EXCEPTION 'Recheck inventory before confirming a late payment';
    END IF;
    PERFORM 1 FROM room_inventory
    WHERE room_type_id = stay.room_type_id AND stay_date >= stay.check_in AND stay_date < stay.check_out
    ORDER BY stay_date FOR UPDATE;
    UPDATE room_inventory
    SET held = held - stay.rooms, booked = booked + CASE WHEN confirm_booking THEN stay.rooms ELSE 0 END
    WHERE room_type_id = stay.room_type_id AND stay_date >= stay.check_in AND stay_date < stay.check_out;
    GET DIAGNOSTICS affected = ROW_COUNT;
    IF affected <> stay.check_out - stay.check_in THEN RAISE EXCEPTION 'Missing inventory rows'; END IF;
    UPDATE inventory_holds SET released_at = clock_timestamp(),
        confirmed_at = CASE WHEN confirm_booking THEN clock_timestamp() END WHERE id = active.id;
    UPDATE booking_items SET status = CASE WHEN confirm_booking THEN 'ISSUING'::item_state
        WHEN active.expires_at <= clock_timestamp() THEN 'EXPIRED'::item_state ELSE 'CANCELLED'::item_state END
    WHERE id = item AND status = 'HELD';
    IF NOT FOUND THEN RAISE EXCEPTION 'Booking is no longer held'; END IF;
    RETURN true;
END $$;

-- Reserve both pending and successful refund amounts. Updating the payment row serializes concurrent requests.
CREATE FUNCTION enforce_refund_limit() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    delta bigint := 0;
    parent uuid;
    purchase uuid;
BEGIN
    IF TG_OP = 'UPDATE' AND OLD.payment_id <> NEW.payment_id THEN
        RAISE EXCEPTION 'Cannot transfer a refund to a different payment';
    END IF;
    IF TG_OP <> 'INSERT' AND OLD.status = 'SUCCEEDED' AND (
        TG_OP = 'DELETE' OR OLD.amount IS DISTINCT FROM NEW.amount OR OLD.status IS DISTINCT FROM NEW.status
    ) THEN RAISE EXCEPTION 'Cannot reverse a completed refund by editing its record'; END IF;
    IF TG_OP = 'DELETE' THEN parent := OLD.payment_id; ELSE parent := NEW.payment_id; END IF;
    SELECT order_id INTO STRICT purchase FROM payments WHERE id = parent AND paid_at IS NOT NULL FOR UPDATE;
    IF TG_OP <> 'INSERT' AND OLD.status NOT IN ('FAILED','CANCELLED') THEN
        delta := delta - OLD.amount;
    END IF;
    IF TG_OP <> 'DELETE' THEN
        IF NEW.cancellation_id IS NOT NULL AND NOT EXISTS (
            SELECT FROM cancellations c JOIN booking_items b ON c.booking_item_id = b.id
            WHERE c.id = NEW.cancellation_id AND b.order_id = purchase
        ) THEN RAISE EXCEPTION 'Cancellation and payment refer to different orders'; END IF;
        IF NEW.status NOT IN ('FAILED','CANCELLED') THEN delta := delta + NEW.amount; END IF;
    END IF;
    UPDATE payments SET refund_reserved = refund_reserved + delta WHERE id = parent;
    RETURN NULL;
END $$;
CREATE TRIGGER refund_limit AFTER INSERT OR UPDATE OR DELETE ON refunds
    FOR EACH ROW EXECUTE FUNCTION enforce_refund_limit();

COMMIT;
