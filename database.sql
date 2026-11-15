--
-- PostgreSQL database dump
--

\restrict oQ1zIKicFgfLxIjsfeqMwOIKE9Oc644TzeWrJppmuDnFKKkea3vADfgZVzEvZdi

-- Dumped from database version 18.4 (Homebrew)
-- Dumped by pg_dump version 18.3

-- Started on 2026-06-15 14:04:34 EEST

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 889 (class 1247 OID 17256)
-- Name: age_rating; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.age_rating AS ENUM (
    'PEGI_3',
    'PEGI_7',
    'PEGI_12',
    'PEGI_16',
    'PEGI_18'
);


ALTER TYPE public.age_rating OWNER TO postgres;

--
-- TOC entry 907 (class 1247 OID 17320)
-- Name: giveaway_status; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.giveaway_status AS ENUM (
    'upcoming',
    'active',
    'ended',
    'cancelled'
);


ALTER TYPE public.giveaway_status OWNER TO postgres;

--
-- TOC entry 892 (class 1247 OID 17268)
-- Name: key_status; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.key_status AS ENUM (
    'available',
    'sold',
    'used',
    'returned',
    'invalid'
);


ALTER TYPE public.key_status OWNER TO postgres;

--
-- TOC entry 895 (class 1247 OID 17280)
-- Name: order_status; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.order_status AS ENUM (
    'pending',
    'paid',
    'completed',
    'cancelled',
    'refunded'
);


ALTER TYPE public.order_status OWNER TO postgres;

--
-- TOC entry 898 (class 1247 OID 17292)
-- Name: payment_method; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.payment_method AS ENUM (
    'paypal',
    'credit_card',
    'debit_card',
    'bank_transfer'
);


ALTER TYPE public.payment_method OWNER TO postgres;

--
-- TOC entry 901 (class 1247 OID 17302)
-- Name: payment_status; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.payment_status AS ENUM (
    'pending',
    'completed',
    'failed',
    'refunded'
);


ALTER TYPE public.payment_status OWNER TO postgres;

--
-- TOC entry 904 (class 1247 OID 17312)
-- Name: prize_type; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.prize_type AS ENUM (
    'free_key',
    'discount',
    'bonus_points'
);


ALTER TYPE public.prize_type OWNER TO postgres;

--
-- TOC entry 910 (class 1247 OID 17330)
-- Name: support_status; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.support_status AS ENUM (
    'open',
    'in_progress',
    'resolved'
);


ALTER TYPE public.support_status OWNER TO postgres;

--
-- TOC entry 886 (class 1247 OID 17248)
-- Name: user_role; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.user_role AS ENUM (
    'client',
    'admin',
    'support'
);


ALTER TYPE public.user_role OWNER TO postgres;

--
-- TOC entry 253 (class 1255 OID 17870)
-- Name: mark_key_as_sold(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.mark_key_as_sold() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    -- Jei užsakymo punktas yra žaidimo pirkimas
    IF NEW.game_key_id IS NOT NULL THEN
        UPDATE game_key
        SET status = 'sold',
            sold_at = NOW(),
            updated_at = NOW()
        WHERE game_key_id = NEW.game_key_id;
    
    -- Jei užsakymo punktas yra DLC pirkimas
    ELSIF NEW.dlc_key_id IS NOT NULL THEN
        UPDATE dlc_key
        SET status = 'sold',
            sold_at = NOW(),
            updated_at = NOW()
        WHERE dlc_key_id = NEW.dlc_key_id;
    END IF;
    
    RETURN NEW;
END;
$$;


ALTER FUNCTION public.mark_key_as_sold() OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 252 (class 1259 OID 17906)
-- Name: cart_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cart_item (
    cart_item_id bigint NOT NULL,
    client_id bigint NOT NULL,
    game_id bigint,
    dlc_id bigint,
    added_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT cart_item_check CHECK ((((game_id IS NOT NULL) AND (dlc_id IS NULL)) OR ((game_id IS NULL) AND (dlc_id IS NOT NULL))))
);


ALTER TABLE public.cart_item OWNER TO postgres;

--
-- TOC entry 251 (class 1259 OID 17905)
-- Name: cart_item_cart_item_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cart_item_cart_item_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cart_item_cart_item_id_seq OWNER TO postgres;

--
-- TOC entry 4152 (class 0 OID 0)
-- Dependencies: 251
-- Name: cart_item_cart_item_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.cart_item_cart_item_id_seq OWNED BY public.cart_item.cart_item_id;


--
-- TOC entry 222 (class 1259 OID 17361)
-- Name: client_profile; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.client_profile (
    client_id bigint NOT NULL,
    user_id bigint NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    birth_date date NOT NULL,
    country character varying(100) NOT NULL,
    address character varying(100) NOT NULL,
    phone_number character varying(20),
    username character varying(50),
    profile_picture character varying(100),
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.client_profile OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 17360)
-- Name: client_profile_client_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.client_profile_client_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.client_profile_client_id_seq OWNER TO postgres;

--
-- TOC entry 4155 (class 0 OID 0)
-- Dependencies: 221
-- Name: client_profile_client_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.client_profile_client_id_seq OWNED BY public.client_profile.client_id;


--
-- TOC entry 236 (class 1259 OID 17527)
-- Name: dlc; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.dlc (
    dlc_id bigint NOT NULL,
    title character varying(200) NOT NULL,
    description character varying(2000) NOT NULL,
    price numeric(10,2) NOT NULL,
    release_date date NOT NULL,
    image_url character varying(200),
    game_id bigint NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT dlc_price_check CHECK ((price >= (0)::numeric))
);


ALTER TABLE public.dlc OWNER TO postgres;

--
-- TOC entry 238 (class 1259 OID 17554)
-- Name: dlc_discount; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.dlc_discount (
    dlc_discount_id bigint NOT NULL,
    dlc_id bigint NOT NULL,
    sale_price numeric(10,2) NOT NULL,
    start_date timestamp without time zone NOT NULL,
    end_date timestamp without time zone NOT NULL,
    description character varying(500),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT dlc_discount_check CHECK ((end_date > start_date)),
    CONSTRAINT dlc_discount_sale_price_check CHECK ((sale_price >= (0)::numeric))
);


ALTER TABLE public.dlc_discount OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 17553)
-- Name: dlc_discount_dlc_discount_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.dlc_discount_dlc_discount_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.dlc_discount_dlc_discount_id_seq OWNER TO postgres;

--
-- TOC entry 4159 (class 0 OID 0)
-- Dependencies: 237
-- Name: dlc_discount_dlc_discount_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.dlc_discount_dlc_discount_id_seq OWNED BY public.dlc_discount.dlc_discount_id;


--
-- TOC entry 235 (class 1259 OID 17526)
-- Name: dlc_dlc_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.dlc_dlc_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.dlc_dlc_id_seq OWNER TO postgres;

--
-- TOC entry 4161 (class 0 OID 0)
-- Dependencies: 235
-- Name: dlc_dlc_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.dlc_dlc_id_seq OWNED BY public.dlc.dlc_id;


--
-- TOC entry 242 (class 1259 OID 17602)
-- Name: dlc_key; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.dlc_key (
    dlc_key_id bigint NOT NULL,
    key_value character varying(100) NOT NULL,
    dlc_id bigint NOT NULL,
    status public.key_status DEFAULT 'available'::public.key_status NOT NULL,
    sold_at timestamp without time zone,
    used_at timestamp without time zone,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.dlc_key OWNER TO postgres;

--
-- TOC entry 241 (class 1259 OID 17601)
-- Name: dlc_key_dlc_key_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.dlc_key_dlc_key_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.dlc_key_dlc_key_id_seq OWNER TO postgres;

--
-- TOC entry 4164 (class 0 OID 0)
-- Dependencies: 241
-- Name: dlc_key_dlc_key_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.dlc_key_dlc_key_id_seq OWNED BY public.dlc_key.dlc_key_id;


--
-- TOC entry 224 (class 1259 OID 17388)
-- Name: employee_profile; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.employee_profile (
    employee_id bigint NOT NULL,
    user_id bigint NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    birth_date date NOT NULL,
    hire_date date NOT NULL,
    phone_number character varying(20) NOT NULL,
    profile_picture character varying(100),
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.employee_profile OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 17387)
-- Name: employee_profile_employee_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.employee_profile_employee_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.employee_profile_employee_id_seq OWNER TO postgres;

--
-- TOC entry 4167 (class 0 OID 0)
-- Dependencies: 223
-- Name: employee_profile_employee_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.employee_profile_employee_id_seq OWNED BY public.employee_profile.employee_id;


--
-- TOC entry 230 (class 1259 OID 17450)
-- Name: game; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.game (
    game_id bigint NOT NULL,
    title character varying(200) NOT NULL,
    description character varying(2000) NOT NULL,
    price numeric(10,2) NOT NULL,
    release_date date NOT NULL,
    age_rating public.age_rating NOT NULL,
    image_url character varying(200),
    publisher_id bigint NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT game_price_check CHECK ((price >= (0)::numeric))
);


ALTER TABLE public.game OWNER TO postgres;

--
-- TOC entry 234 (class 1259 OID 17502)
-- Name: game_discount; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.game_discount (
    discount_id bigint NOT NULL,
    game_id bigint NOT NULL,
    sale_price numeric(10,2) NOT NULL,
    start_date timestamp without time zone NOT NULL,
    end_date timestamp without time zone NOT NULL,
    description character varying(500),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT game_discount_check CHECK ((end_date > start_date)),
    CONSTRAINT game_discount_sale_price_check CHECK ((sale_price >= (0)::numeric))
);


ALTER TABLE public.game_discount OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 17501)
-- Name: game_discount_discount_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.game_discount_discount_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.game_discount_discount_id_seq OWNER TO postgres;

--
-- TOC entry 4171 (class 0 OID 0)
-- Dependencies: 233
-- Name: game_discount_discount_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.game_discount_discount_id_seq OWNED BY public.game_discount.discount_id;


--
-- TOC entry 229 (class 1259 OID 17449)
-- Name: game_game_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.game_game_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.game_game_id_seq OWNER TO postgres;

--
-- TOC entry 4173 (class 0 OID 0)
-- Dependencies: 229
-- Name: game_game_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.game_game_id_seq OWNED BY public.game.game_id;


--
-- TOC entry 232 (class 1259 OID 17478)
-- Name: game_genre; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.game_genre (
    game_genre_id bigint NOT NULL,
    game_id bigint NOT NULL,
    genre_id bigint NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.game_genre OWNER TO postgres;

--
-- TOC entry 231 (class 1259 OID 17477)
-- Name: game_genre_game_genre_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.game_genre_game_genre_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.game_genre_game_genre_id_seq OWNER TO postgres;

--
-- TOC entry 4176 (class 0 OID 0)
-- Dependencies: 231
-- Name: game_genre_game_genre_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.game_genre_game_genre_id_seq OWNED BY public.game_genre.game_genre_id;


--
-- TOC entry 240 (class 1259 OID 17579)
-- Name: game_key; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.game_key (
    game_key_id bigint NOT NULL,
    key_value character varying(100) NOT NULL,
    game_id bigint NOT NULL,
    status public.key_status DEFAULT 'available'::public.key_status NOT NULL,
    sold_at timestamp without time zone,
    used_at timestamp without time zone,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.game_key OWNER TO postgres;

--
-- TOC entry 239 (class 1259 OID 17578)
-- Name: game_key_game_key_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.game_key_game_key_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.game_key_game_key_id_seq OWNER TO postgres;

--
-- TOC entry 4179 (class 0 OID 0)
-- Dependencies: 239
-- Name: game_key_game_key_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.game_key_game_key_id_seq OWNED BY public.game_key.game_key_id;


--
-- TOC entry 228 (class 1259 OID 17435)
-- Name: genre; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.genre (
    genre_id bigint NOT NULL,
    name character varying(50) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.genre OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 17434)
-- Name: genre_genre_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.genre_genre_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.genre_genre_id_seq OWNER TO postgres;

--
-- TOC entry 4182 (class 0 OID 0)
-- Dependencies: 227
-- Name: genre_genre_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.genre_genre_id_seq OWNED BY public.genre.genre_id;


--
-- TOC entry 246 (class 1259 OID 17649)
-- Name: order_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.order_item (
    order_item_id bigint NOT NULL,
    order_id bigint NOT NULL,
    game_key_id bigint,
    dlc_key_id bigint,
    purchase_price numeric(10,2) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT order_item_check CHECK ((((game_key_id IS NOT NULL) AND (dlc_key_id IS NULL)) OR ((game_key_id IS NULL) AND (dlc_key_id IS NOT NULL)))),
    CONSTRAINT order_item_purchase_price_check CHECK ((purchase_price >= (0)::numeric))
);


ALTER TABLE public.order_item OWNER TO postgres;

--
-- TOC entry 245 (class 1259 OID 17648)
-- Name: order_item_order_item_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.order_item_order_item_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.order_item_order_item_id_seq OWNER TO postgres;

--
-- TOC entry 4185 (class 0 OID 0)
-- Dependencies: 245
-- Name: order_item_order_item_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.order_item_order_item_id_seq OWNED BY public.order_item.order_item_id;


--
-- TOC entry 244 (class 1259 OID 17625)
-- Name: orders; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.orders (
    order_id bigint NOT NULL,
    client_id bigint NOT NULL,
    order_date timestamp without time zone DEFAULT now() NOT NULL,
    total_amount numeric(10,2) NOT NULL,
    status public.order_status DEFAULT 'pending'::public.order_status NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT orders_total_amount_check CHECK ((total_amount >= (0)::numeric))
);


ALTER TABLE public.orders OWNER TO postgres;

--
-- TOC entry 243 (class 1259 OID 17624)
-- Name: orders_order_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.orders_order_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.orders_order_id_seq OWNER TO postgres;

--
-- TOC entry 4188 (class 0 OID 0)
-- Dependencies: 243
-- Name: orders_order_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.orders_order_id_seq OWNED BY public.orders.order_id;


--
-- TOC entry 248 (class 1259 OID 17678)
-- Name: payment; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.payment (
    payment_id bigint NOT NULL,
    order_id bigint NOT NULL,
    amount numeric(10,2) NOT NULL,
    payment_method public.payment_method NOT NULL,
    payment_status public.payment_status DEFAULT 'pending'::public.payment_status NOT NULL,
    payment_date timestamp without time zone DEFAULT now() NOT NULL,
    transaction_id character varying(255),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT payment_amount_check CHECK ((amount >= (0)::numeric))
);


ALTER TABLE public.payment OWNER TO postgres;

--
-- TOC entry 247 (class 1259 OID 17677)
-- Name: payment_payment_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.payment_payment_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.payment_payment_id_seq OWNER TO postgres;

--
-- TOC entry 4191 (class 0 OID 0)
-- Dependencies: 247
-- Name: payment_payment_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.payment_payment_id_seq OWNED BY public.payment.payment_id;


--
-- TOC entry 226 (class 1259 OID 17413)
-- Name: publisher; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.publisher (
    publisher_id bigint NOT NULL,
    name character varying(150) NOT NULL,
    country character varying(100) NOT NULL,
    email character varying(255),
    phone_number character varying(20),
    website character varying(200),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.publisher OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 17412)
-- Name: publisher_publisher_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.publisher_publisher_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.publisher_publisher_id_seq OWNER TO postgres;

--
-- TOC entry 4194 (class 0 OID 0)
-- Dependencies: 225
-- Name: publisher_publisher_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.publisher_publisher_id_seq OWNED BY public.publisher.publisher_id;


--
-- TOC entry 250 (class 1259 OID 17704)
-- Name: review; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.review (
    review_id bigint NOT NULL,
    client_id bigint NOT NULL,
    game_id bigint NOT NULL,
    rating integer NOT NULL,
    comment character varying(2000) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT review_rating_check CHECK (((rating >= 1) AND (rating <= 5)))
);


ALTER TABLE public.review OWNER TO postgres;

--
-- TOC entry 249 (class 1259 OID 17703)
-- Name: review_review_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.review_review_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.review_review_id_seq OWNER TO postgres;

--
-- TOC entry 4197 (class 0 OID 0)
-- Dependencies: 249
-- Name: review_review_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.review_review_id_seq OWNED BY public.review.review_id;


--
-- TOC entry 220 (class 1259 OID 17338)
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    user_id bigint NOT NULL,
    email character varying(255) NOT NULL,
    password_hash character varying(255) NOT NULL,
    role public.user_role NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    email_verified boolean DEFAULT false NOT NULL,
    last_login timestamp without time zone,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.users OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 17337)
-- Name: users_user_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.users_user_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.users_user_id_seq OWNER TO postgres;

--
-- TOC entry 4200 (class 0 OID 0)
-- Dependencies: 219
-- Name: users_user_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.users_user_id_seq OWNED BY public.users.user_id;


--
-- TOC entry 3857 (class 2604 OID 17937)
-- Name: cart_item cart_item_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cart_item ALTER COLUMN cart_item_id SET DEFAULT nextval('public.cart_item_cart_item_id_seq'::regclass);


--
-- TOC entry 3810 (class 2604 OID 17991)
-- Name: client_profile client_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.client_profile ALTER COLUMN client_id SET DEFAULT nextval('public.client_profile_client_id_seq'::regclass);


--
-- TOC entry 3828 (class 2604 OID 18051)
-- Name: dlc dlc_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc ALTER COLUMN dlc_id SET DEFAULT nextval('public.dlc_dlc_id_seq'::regclass);


--
-- TOC entry 3831 (class 2604 OID 18099)
-- Name: dlc_discount dlc_discount_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc_discount ALTER COLUMN dlc_discount_id SET DEFAULT nextval('public.dlc_discount_dlc_discount_id_seq'::regclass);


--
-- TOC entry 3838 (class 2604 OID 18121)
-- Name: dlc_key dlc_key_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc_key ALTER COLUMN dlc_key_id SET DEFAULT nextval('public.dlc_key_dlc_key_id_seq'::regclass);


--
-- TOC entry 3812 (class 2604 OID 18146)
-- Name: employee_profile employee_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.employee_profile ALTER COLUMN employee_id SET DEFAULT nextval('public.employee_profile_employee_id_seq'::regclass);


--
-- TOC entry 3820 (class 2604 OID 18175)
-- Name: game game_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game ALTER COLUMN game_id SET DEFAULT nextval('public.game_game_id_seq'::regclass);


--
-- TOC entry 3825 (class 2604 OID 18236)
-- Name: game_discount discount_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_discount ALTER COLUMN discount_id SET DEFAULT nextval('public.game_discount_discount_id_seq'::regclass);


--
-- TOC entry 3823 (class 2604 OID 18258)
-- Name: game_genre game_genre_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_genre ALTER COLUMN game_genre_id SET DEFAULT nextval('public.game_genre_game_genre_id_seq'::regclass);


--
-- TOC entry 3834 (class 2604 OID 18293)
-- Name: game_key game_key_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_key ALTER COLUMN game_key_id SET DEFAULT nextval('public.game_key_game_key_id_seq'::regclass);


--
-- TOC entry 3817 (class 2604 OID 18318)
-- Name: genre genre_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.genre ALTER COLUMN genre_id SET DEFAULT nextval('public.genre_genre_id_seq'::regclass);


--
-- TOC entry 3847 (class 2604 OID 18332)
-- Name: order_item order_item_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.order_item ALTER COLUMN order_item_id SET DEFAULT nextval('public.order_item_order_item_id_seq'::regclass);


--
-- TOC entry 3842 (class 2604 OID 18370)
-- Name: orders order_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.orders ALTER COLUMN order_id SET DEFAULT nextval('public.orders_order_id_seq'::regclass);


--
-- TOC entry 3849 (class 2604 OID 18398)
-- Name: payment payment_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment ALTER COLUMN payment_id SET DEFAULT nextval('public.payment_payment_id_seq'::regclass);


--
-- TOC entry 3814 (class 2604 OID 18416)
-- Name: publisher publisher_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.publisher ALTER COLUMN publisher_id SET DEFAULT nextval('public.publisher_publisher_id_seq'::regclass);


--
-- TOC entry 3854 (class 2604 OID 18445)
-- Name: review review_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.review ALTER COLUMN review_id SET DEFAULT nextval('public.review_review_id_seq'::regclass);


--
-- TOC entry 3805 (class 2604 OID 18486)
-- Name: users user_id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users ALTER COLUMN user_id SET DEFAULT nextval('public.users_user_id_seq'::regclass);


--
-- TOC entry 4144 (class 0 OID 17906)
-- Dependencies: 252
-- Data for Name: cart_item; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.cart_item (cart_item_id, client_id, game_id, dlc_id, added_at) FROM stdin;
\.


--
-- TOC entry 4114 (class 0 OID 17361)
-- Dependencies: 222
-- Data for Name: client_profile; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.client_profile (client_id, user_id, first_name, last_name, birth_date, country, address, phone_number, username, profile_picture, updated_at) FROM stdin;
1	1	Jonas	Petraitis	1990-05-15	Lietuva	Gedimino pr. 25, Vilnius	+37065712347	jonas_pro	https://mano.parduotuve.lt/avatars/1.jpg	2026-05-04 12:29:05.060403
2	2	Eglė	Kazlauskienė	1992-08-22	Lietuva	Laisvės al. 50, Kaunas	+37061234002	egle_gamer	https://mano.parduotuve.lt/avatars/2.jpg	2026-05-04 12:29:05.060403
3	3	Mantas	Vilkas	1988-03-10	Lietuva	Vilniaus g. 10, Klaipėda	+37061234003	\N	\N	2026-05-04 12:29:05.060403
4	4	Aistė	Šukytė	1995-11-05	Lietuva	Tilto g. 15, Šiauliai	\N	aiste95	https://mano.parduotuve.lt/avatars/4.jpg	2026-05-04 12:29:05.060403
5	5	Rokas	Jankūnas	1985-07-18	Lietuva	Žvejų g. 22, Panevėžys	+37061234005	rokas_j	\N	2026-05-04 12:29:05.060403
6	6	Karolina	Vaitkevičiūtė	1998-02-25	Lietuva	Pilies g. 8, Vilnius	+37061234006	karolina_v	https://mano.parduotuve.lt/avatars/6.jpg	2026-05-04 12:29:05.060403
7	7	Tomas	Norkus	1991-09-30	Lietuva	Aušros g. 12, Marijampolė	+37061234007	\N	\N	2026-05-04 12:29:05.060403
8	8	Goda	Stankevičienė	1993-04-12	Lietuva	Kalno g. 5, Alytus	+37061234008	goda_s	https://mano.parduotuve.lt/avatars/8.jpg	2026-05-04 12:29:05.060403
9	9	Lukas	Bagdonas	1987-12-08	Lietuva	Žemaitės g. 30, Mažeikiai	+37061234009	lukas_b	\N	2026-05-04 12:29:05.060403
10	19	Karolis	Karoliauskas	2026-05-01	Lietuva	Gedo 9	\N	\N	\N	2026-05-06 15:31:43.815
\.


--
-- TOC entry 4128 (class 0 OID 17527)
-- Dependencies: 236
-- Data for Name: dlc; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.dlc (dlc_id, title, description, price, release_date, image_url, game_id, created_at, updated_at) FROM stdin;
1	Hearts of Stone	Pirmasis Witcher 3 papildymas – Olgierd von Everec istorija.	9.99	2015-10-13	/uploads/dlc/heartsofstone.jpeg	1	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
2	Blood and Wine	Antrasis Witcher 3 papildymas – kelionė į Toussaint.	19.99	2016-05-31	/uploads/dlc/bloodofwine.jpeg	1	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
3	Dawnguard	Skyrim papildymas su vampyrais ir Dawnguard ordinu.	19.99	2012-08-02	/uploads/dlc/dawnguard.jpg	2	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
5	Dragonborn	Trečiasis Skyrim papildymas – kelionė į Solstheimą.	19.99	2012-12-04	/uploads/dlc/dragonborn.jpg	2	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
9	Shadow of the Erdtree	Elden Ring papildymas – mistinis Lands Between regionas.	39.99	2024-06-21	/uploads/dlc/shadowoftheerdtree.jpg	9	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
4	Hearthfire	Skyrim papildymas leidžiantis statyti namus.	4.99	2012-09-04	/uploads/dlc/hearthfire.png	2	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
6	Dawn of Ragnarök	AC Valhalla papildymas – kelionė į Svartalfheimą.	39.99	2022-03-10	/uploads/dlc/dawnofragnarok.jpeg	3	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
7	Wrath of the Druids	AC Valhalla papildymas Airijoje.	24.99	2021-05-13	/uploads/dlc/wrathofthedruids.jpeg	3	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
8	Cayo Perico Heist	GTA Online papildymas su nauju kazino apiplėšimu.	0.00	2020-12-15	/uploads/dlc/cayopericoheist.jpeg	4	2026-05-04 12:35:10.585808	2026-05-04 12:35:10.585808
\.


--
-- TOC entry 4130 (class 0 OID 17554)
-- Dependencies: 238
-- Data for Name: dlc_discount; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.dlc_discount (dlc_discount_id, dlc_id, sale_price, start_date, end_date, description, created_at, updated_at) FROM stdin;
2	2	9.99	2025-11-25 00:00:00	2025-12-01 23:59:59	Black Friday 2025	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
3	3	9.99	2025-07-01 00:00:00	2025-07-15 23:59:59	Vasaros akcija	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
4	4	2.49	2025-12-20 00:00:00	2026-01-05 23:59:59	Kalėdinė akcija 2025	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
5	5	9.99	2025-09-01 00:00:00	2025-09-30 23:59:59	Rugsėjo akcija	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
6	6	19.99	2025-12-20 00:00:00	2026-01-05 23:59:59	Kalėdinė akcija 2025	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
7	7	12.49	2025-03-20 00:00:00	2025-04-05 23:59:59	Pavasario akcija	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
8	8	0.00	2025-01-01 00:00:00	2025-12-31 23:59:59	Visus metus nemokamai	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
9	9	19.99	2025-12-20 00:00:00	2026-01-05 23:59:59	Kalėdinė akcija 2025	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
1	1	4.99	2025-11-25 00:00:00	2027-12-01 23:59:59	Black Friday 2025	2026-05-04 12:35:21.914268	2026-05-04 12:35:21.914268
\.


--
-- TOC entry 4134 (class 0 OID 17602)
-- Dependencies: 242
-- Data for Name: dlc_key; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.dlc_key (dlc_key_id, key_value, dlc_id, status, sold_at, used_at, created_at, updated_at) FROM stdin;
1	HOS-CDPR-DLC1-AAAAA-11111	1	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
2	BAW-CDPR-DLC2-AAAAA-22222	2	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
3	DG-BSTHD-DLC1-BBBBB-33333	3	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
4	HF-BSTHD-DLC2-BBBBB-44444	4	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
5	DB-BSTHD-DLC3-BBBBB-55555	5	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
6	DOR-UBSFT-DLC1-CCCCC-66666	6	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
7	WOD-UBSFT-DLC2-CCCCC-77777	7	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
8	CPH-RKSTR-DLC1-DDDDD-88888	8	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
9	SOTE-FRMSF-DLC1-HHHHH-99999	9	available	\N	\N	2026-05-04 12:35:43.682722	2026-05-04 12:35:43.682722
\.


--
-- TOC entry 4116 (class 0 OID 17388)
-- Dependencies: 224
-- Data for Name: employee_profile; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.employee_profile (employee_id, user_id, first_name, last_name, birth_date, hire_date, phone_number, profile_picture, updated_at) FROM stdin;
1	10	Marija	Vainauskienė	1980-06-15	2023-01-10	+37060000010	https://cdn.parduotuve.lt/avatars/emp10.jpg	2026-05-04 12:33:21.859652
2	11	Andrius	Kulikauskas	1982-09-22	2023-03-05	+37060000011	https://cdn.parduotuve.lt/avatars/emp11.jpg	2026-05-04 12:33:21.859652
3	12	Rita	Žemaitienė	1985-04-08	2023-06-15	+37060000012	\N	2026-05-04 12:33:21.859652
4	13	Darius	Gudas	1978-11-30	2024-01-20	+37060000013	https://cdn.parduotuve.lt/avatars/emp13.jpg	2026-05-04 12:33:21.859652
5	14	Vaida	Mockienė	1987-02-14	2024-04-10	+37060000014	\N	2026-05-04 12:33:21.859652
6	15	Saulius	Maciulevičius	1990-08-25	2024-07-01	+37060000015	https://cdn.parduotuve.lt/avatars/emp15.jpg	2026-05-04 12:33:21.859652
7	16	Inga	Petrauskienė	1986-12-03	2024-09-15	+37060000016	\N	2026-05-04 12:33:21.859652
8	17	Gediminas	Žukauskas	1989-05-19	2024-11-20	+37060000017	https://cdn.parduotuve.lt/avatars/emp17.jpg	2026-05-04 12:33:21.859652
9	18	Diana	Stankevičiūtė	1992-10-07	2025-02-01	+37060000018	\N	2026-05-04 12:33:21.859652
\.


--
-- TOC entry 4122 (class 0 OID 17450)
-- Dependencies: 230
-- Data for Name: game; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.game (game_id, title, description, price, release_date, age_rating, image_url, publisher_id, created_at, updated_at) FROM stdin;
1	The Witcher 3: Wild Hunt	Epinis atviro pasaulio RPG, sekantis Geralto iš Rivijos nuotykius monstrais kupinose žemėse.	39.99	2015-05-19	PEGI_18	/uploads/games/witcher3.jpeg	1	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
6	Final Fantasy XVI	Šiuolaikinis JRPG su epinė kovos sistema ir pasaulio kūryba.	69.99	2023-06-22	PEGI_16	/uploads/games/finalfantasy.jpeg	6	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
8	Half-Life: Alyx	VR pirmojo asmens šaulys, sekantis Alyx Vance kovą su Combine.	49.99	2020-03-23	PEGI_16	/uploads/games/halflifealyx.jpeg	8	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
9	Elden Ring	Atviro pasaulio Souls-like žaidimas, sukurtas kartu su George R.R. Martin.	59.99	2022-02-25	PEGI_16	/uploads/games/eldenring.jpeg	9	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
3	Assassin's Creed Valhalla	Vikingų eros nuotykių žaidimas su istorine fikcija.	49.99	2020-11-10	PEGI_18	/uploads/games/valhalla.jpg	3	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
5	FIFA 24	Naujausias FIFA serijos futbolo simuliatorius.	59.99	2023-09-29	PEGI_3	/uploads/games/fifa24.jpg	5	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
2	The Elder Scrolls V: Skyrim	Klasikinis RPG su milžinišku atviru pasauliu ir drakonais.	19.99	2011-11-11	PEGI_18	/uploads/games/skyrim.png	2	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
4	Grand Theft Auto V	Atviro pasaulio nusikaltimų ir veiksmo žaidimas trijų herojų istorijai.	29.99	2013-09-17	PEGI_18	/uploads/games/gtav.jpg	4	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
7	Call of Duty: Modern Warfare III	Pirmojo asmens šaulys su intensyvia kompanija ir multiplayer.	59.99	2023-11-10	PEGI_18	/uploads/games/codmw.jpg	7	2026-05-04 12:34:28.865379	2026-05-04 12:34:28.865379
\.


--
-- TOC entry 4126 (class 0 OID 17502)
-- Dependencies: 234
-- Data for Name: game_discount; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.game_discount (discount_id, game_id, sale_price, start_date, end_date, description, created_at, updated_at) FROM stdin;
2	2	9.99	2025-11-25 00:00:00	2025-12-01 23:59:59	Black Friday 2025 -50%	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
3	3	29.99	2025-12-20 00:00:00	2026-01-05 23:59:59	Kalėdinė akcija 2025	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
4	4	14.99	2025-07-01 00:00:00	2025-07-15 23:59:59	Vasaros išpardavimas	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
5	5	39.99	2025-09-01 00:00:00	2025-09-30 23:59:59	Naujųjų sezonų akcija	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
6	6	49.99	2025-12-20 00:00:00	2026-01-05 23:59:59	Kalėdinė akcija 2025	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
7	7	39.99	2025-11-25 00:00:00	2025-12-01 23:59:59	Black Friday 2025	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
8	8	29.99	2025-03-20 00:00:00	2025-04-05 23:59:59	Pavasario akcija	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
9	9	39.99	2025-12-20 00:00:00	2026-01-05 23:59:59	Kalėdinė akcija 2025	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
1	1	19.99	2025-11-25 00:00:00	2027-12-01 23:59:59	Black Friday 2025 -50%	2026-05-04 12:34:53.202741	2026-05-04 12:34:53.202741
\.


--
-- TOC entry 4124 (class 0 OID 17478)
-- Dependencies: 232
-- Data for Name: game_genre; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.game_genre (game_genre_id, game_id, genre_id, created_at) FROM stdin;
2	2	1	2026-05-04 12:34:38.44738
3	3	4	2026-05-04 12:34:38.44738
4	4	4	2026-05-04 12:34:38.44738
5	5	6	2026-05-04 12:34:38.44738
6	6	1	2026-05-04 12:34:38.44738
7	7	2	2026-05-04 12:34:38.44738
8	8	2	2026-05-04 12:34:38.44738
9	9	1	2026-05-04 12:34:38.44738
1	1	1	2026-05-04 12:34:38.44738
\.


--
-- TOC entry 4132 (class 0 OID 17579)
-- Dependencies: 240
-- Data for Name: game_key; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.game_key (game_key_id, key_value, game_id, status, sold_at, used_at, created_at, updated_at) FROM stdin;
1	WTCHR-3CDPR-XXXX1-AAAAA-11111	1	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
2	WTCHR-3CDPR-XXXX2-AAAAA-22222	1	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
3	SKYRM-BSTHD-XXXX1-BBBBB-33333	2	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
4	ACVAL-UBSFT-XXXX1-CCCCC-44444	3	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
5	GTAV5-RKSTR-XXXX1-DDDDD-55555	4	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
6	FIFA24-EAEA-XXXX1-EEEEE-66666	5	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
7	FFXVI-SQENX-XXXX1-FFFFF-77777	6	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
8	COD3-ACTVS-XXXX1-GGGGG-88888	7	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
9	ELDEN-FRMSF-XXXX1-HHHHH-99999	9	available	\N	\N	2026-05-04 12:35:38.323209	2026-05-04 12:35:38.323209
\.


--
-- TOC entry 4120 (class 0 OID 17435)
-- Dependencies: 228
-- Data for Name: genre; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.genre (genre_id, name, created_at, updated_at) FROM stdin;
1	RPG	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
2	FPS	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
3	Strategija	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
4	Nuotykiai	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
5	Simuliacija	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
6	Sportas	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
7	Lenktynės	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
8	Siaubas	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
9	Indie	2026-05-04 12:33:57.664026	2026-05-04 12:33:57.664026
\.


--
-- TOC entry 4138 (class 0 OID 17649)
-- Dependencies: 246
-- Data for Name: order_item; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.order_item (order_item_id, order_id, game_key_id, dlc_key_id, purchase_price, created_at) FROM stdin;
1	1	1	\N	39.99	2026-05-04 12:35:52.9284
2	2	3	\N	19.99	2026-05-04 12:35:52.9284
3	3	\N	1	9.99	2026-05-04 12:35:52.9284
4	4	4	\N	49.99	2026-05-04 12:35:52.9284
5	5	\N	2	19.99	2026-05-04 12:35:52.9284
6	6	5	\N	29.99	2026-05-04 12:35:52.9284
7	7	\N	3	19.99	2026-05-04 12:35:52.9284
8	8	6	\N	59.99	2026-05-04 12:35:52.9284
9	9	\N	4	4.99	2026-05-04 12:35:52.9284
\.


--
-- TOC entry 4136 (class 0 OID 17625)
-- Dependencies: 244
-- Data for Name: orders; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.orders (order_id, client_id, order_date, total_amount, status, created_at, updated_at) FROM stdin;
1	1	2025-04-10 15:25:00	39.99	completed	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
2	2	2025-04-11 12:30:00	19.99	completed	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
3	3	2025-04-12 18:00:00	9.99	completed	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
4	4	2025-04-13 09:15:00	49.99	completed	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
5	5	2025-04-13 20:45:00	19.99	completed	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
6	6	2025-04-14 11:00:00	29.99	completed	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
7	7	2025-04-14 16:30:00	19.99	paid	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
8	8	2025-04-15 10:00:00	59.99	paid	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
9	9	2025-04-15 14:20:00	4.99	pending	2026-05-04 12:35:49.004585	2026-05-04 12:35:49.004585
\.


--
-- TOC entry 4140 (class 0 OID 17678)
-- Dependencies: 248
-- Data for Name: payment; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.payment (payment_id, order_id, amount, payment_method, payment_status, payment_date, transaction_id, created_at, updated_at) FROM stdin;
1	1	39.99	paypal	completed	2025-04-10 15:28:00	PAYPAL-TX-001	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
2	2	19.99	credit_card	completed	2025-04-11 12:33:00	STRIPE-TX-002	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
3	3	9.99	paypal	completed	2025-04-12 18:02:00	PAYPAL-TX-003	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
4	4	49.99	debit_card	completed	2025-04-13 09:18:00	STRIPE-TX-004	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
5	5	19.99	paypal	completed	2025-04-13 20:48:00	PAYPAL-TX-005	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
6	6	29.99	credit_card	completed	2025-04-14 11:03:00	STRIPE-TX-006	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
7	7	19.99	bank_transfer	completed	2025-04-14 17:00:00	BANK-TX-007	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
8	8	59.99	paypal	completed	2025-04-15 10:03:00	PAYPAL-TX-008	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
9	9	4.99	credit_card	pending	2025-04-15 14:22:00	\N	2026-05-04 12:35:57.216675	2026-05-04 12:35:57.216675
\.


--
-- TOC entry 4118 (class 0 OID 17413)
-- Dependencies: 226
-- Data for Name: publisher; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.publisher (publisher_id, name, country, email, phone_number, website, created_at, updated_at) FROM stdin;
1	CD Projekt RED	Lenkija	contact@cdprojektred.com	+48223090700	https://www.cdprojektred.com	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
2	Bethesda Softworks	JAV	info@bethesda.net	+12404544744	https://bethesda.net	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
3	Ubisoft	Prancūzija	support@ubisoft.com	+33148189550	https://www.ubisoft.com	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
4	Rockstar Games	JAV	contact@rockstargames.com	\N	https://www.rockstargames.com	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
5	Electronic Arts	JAV	info@ea.com	+16504714800	https://www.ea.com	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
6	Square Enix	Japonija	support@square-enix.com	+81335134420	https://www.square-enix.com	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
7	Activision Blizzard	JAV	info@activision.com	\N	https://www.activision.com	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
8	Valve Corporation	JAV	gaben@valvesoftware.com	+14258893900	https://www.valvesoftware.com	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
9	FromSoftware	Japonija	contact@fromsoftware.jp	\N	https://www.fromsoftware.jp	2026-05-04 12:33:48.360678	2026-05-04 12:33:48.360678
\.


--
-- TOC entry 4142 (class 0 OID 17704)
-- Dependencies: 250
-- Data for Name: review; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.review (review_id, client_id, game_id, rating, comment, created_at, updated_at) FROM stdin;
1	1	1	5	Geriausias žaidimas, kurį esu žaidęs! Rekomenduoju visiems RPG mėgėjams.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
2	2	2	5	Skyrim vis dar magiškas, net po daug metų.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
3	3	4	4	GTA V – klasika, bet kompanijos siužetas trumputis.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
4	4	3	4	Vikingų atmosfera tikrai gera, bet žemėlapis šiek tiek per didelis.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
5	5	5	3	FIFA – tas pats kaip pernai. Tinka tik fanams.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
6	6	6	5	Final Fantasy XVI – vizualiai stulbinantis žaidimas.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
7	7	9	5	Elden Ring – šedevras. Sunku, bet labai įtraukianti istorija.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
8	8	7	2	COD MW3 nuvylė. Kompanija per trumpa, multiplayer pakartoja seną.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
9	9	8	5	Half-Life: Alyx – geriausias VR žaidimas. Privaloma turėti VR setupui.	2026-05-04 12:36:01.211499	2026-05-04 12:36:01.211499
\.


--
-- TOC entry 4112 (class 0 OID 17338)
-- Dependencies: 220
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (user_id, email, password_hash, role, is_active, email_verified, last_login, created_at, updated_at) FROM stdin;
1	jonas.petraitis@gmail.com	$2a$10N9qo8uLO	client	t	t	2025-04-15 10:23:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
2	egle.kazlauskiene@gmail.com	$2a$10$hash02	client	t	t	2025-04-14 18:45:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
3	mantas.vilkas@gmail.com	$2a$10$hash03	client	t	f	2025-04-12 09:15:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
4	aiste.sukyte@gmail.com	$2a$10$hash04	client	t	t	2025-04-13 14:30:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
5	rokas.jankunas@gmail.com	$2a$10$hash05	client	t	t	2025-04-10 20:00:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
6	karolina.vaitkeviciute@gmail.com	$2a$10$hash06	client	t	t	2025-04-15 11:00:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
7	tomas.norkus@gmail.com	$2a$10$hash07	client	f	t	2025-03-20 12:00:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
8	goda.stankeviciene@gmail.com	$2a$10$hash08	client	t	t	2025-04-15 16:30:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
9	lukas.bagdonas@gmail.com	$2a$10$hash09	client	t	t	2025-04-14 22:15:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
10	marija.vainauskiene@parduotuve.lt	$2a$10$hash10	admin	t	t	2025-04-15 08:00:00	2026-05-04 12:26:58.141153	2026-05-04 12:26:58.141153
11	andrius.kulikauskas@parduotuve.lt	$2a$10$hash11	admin	t	t	2025-04-15 09:30:00	2026-05-04 12:32:46.418315	2026-05-04 12:32:46.418315
12	rita.zemaitiene@parduotuve.lt	$2a$10$hash12	admin	t	t	2025-04-15 12:00:00	2026-05-04 12:32:46.418315	2026-05-04 12:32:46.418315
13	darius.gudas@parduotuve.lt	$2a$10$hash13	admin	t	t	2025-04-14 16:45:00	2026-05-04 12:32:46.418315	2026-05-04 12:32:46.418315
14	vaida.mockiene@parduotuve.lt	$2a$10$hash14	admin	t	t	2025-04-15 13:00:00	2026-05-04 12:32:46.418315	2026-05-04 12:32:46.418315
15	saulius.maciulevicius@parduotuve.lt	$2a$10$hash15	support	t	t	2025-04-15 09:00:00	2026-05-04 12:32:46.418315	2026-05-04 12:32:46.418315
16	inga.petrauskiene@parduotuve.lt	$2a$10$hash16	support	t	t	2025-04-15 14:00:00	2026-05-04 12:32:46.418315	2026-05-04 12:32:46.418315
17	gediminas.zukauskas@parduotuve.lt	$2a$10$hash17	support	t	t	2025-04-15 11:30:00	2026-05-04 12:32:46.418315	2026-05-04 12:32:46.418315
18	diana.stankeviciute@parduotuve.lt	$2a$10$hash18	support	t	t	2025-04-14 17:00:00	2026-05-04 12:32:46.418315	2026-05-04 12:32:46.418315
19	karolis@gmail.com	$2b$10$3qiL/exGLRaihQ6coFOZLOsO28La1pqPLjqnGr0iE5n2VWV51.8kG	client	t	f	\N	2026-05-06 15:31:43.815	2026-05-06 15:31:43.815
\.


--
-- TOC entry 4202 (class 0 OID 0)
-- Dependencies: 251
-- Name: cart_item_cart_item_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.cart_item_cart_item_id_seq', 1, false);


--
-- TOC entry 4203 (class 0 OID 0)
-- Dependencies: 221
-- Name: client_profile_client_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.client_profile_client_id_seq', 10, true);


--
-- TOC entry 4204 (class 0 OID 0)
-- Dependencies: 237
-- Name: dlc_discount_dlc_discount_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.dlc_discount_dlc_discount_id_seq', 9, true);


--
-- TOC entry 4205 (class 0 OID 0)
-- Dependencies: 235
-- Name: dlc_dlc_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.dlc_dlc_id_seq', 9, true);


--
-- TOC entry 4206 (class 0 OID 0)
-- Dependencies: 241
-- Name: dlc_key_dlc_key_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.dlc_key_dlc_key_id_seq', 9, true);


--
-- TOC entry 4207 (class 0 OID 0)
-- Dependencies: 223
-- Name: employee_profile_employee_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.employee_profile_employee_id_seq', 18, true);


--
-- TOC entry 4208 (class 0 OID 0)
-- Dependencies: 233
-- Name: game_discount_discount_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.game_discount_discount_id_seq', 9, true);


--
-- TOC entry 4209 (class 0 OID 0)
-- Dependencies: 229
-- Name: game_game_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.game_game_id_seq', 14, true);


--
-- TOC entry 4210 (class 0 OID 0)
-- Dependencies: 231
-- Name: game_genre_game_genre_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.game_genre_game_genre_id_seq', 9, true);


--
-- TOC entry 4211 (class 0 OID 0)
-- Dependencies: 239
-- Name: game_key_game_key_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.game_key_game_key_id_seq', 9, true);


--
-- TOC entry 4212 (class 0 OID 0)
-- Dependencies: 227
-- Name: genre_genre_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.genre_genre_id_seq', 29, true);


--
-- TOC entry 4213 (class 0 OID 0)
-- Dependencies: 245
-- Name: order_item_order_item_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.order_item_order_item_id_seq', 9, true);


--
-- TOC entry 4214 (class 0 OID 0)
-- Dependencies: 243
-- Name: orders_order_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.orders_order_id_seq', 9, true);


--
-- TOC entry 4215 (class 0 OID 0)
-- Dependencies: 247
-- Name: payment_payment_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.payment_payment_id_seq', 9, true);


--
-- TOC entry 4216 (class 0 OID 0)
-- Dependencies: 225
-- Name: publisher_publisher_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.publisher_publisher_id_seq', 22, true);


--
-- TOC entry 4217 (class 0 OID 0)
-- Dependencies: 249
-- Name: review_review_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.review_review_id_seq', 9, true);


--
-- TOC entry 4218 (class 0 OID 0)
-- Dependencies: 219
-- Name: users_user_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_user_id_seq', 19, true);


--
-- TOC entry 3938 (class 2606 OID 17939)
-- Name: cart_item cart_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cart_item
    ADD CONSTRAINT cart_item_pkey PRIMARY KEY (cart_item_id);


--
-- TOC entry 3940 (class 2606 OID 17964)
-- Name: cart_item cart_item_unique_dlc; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cart_item
    ADD CONSTRAINT cart_item_unique_dlc UNIQUE (client_id, dlc_id);


--
-- TOC entry 3942 (class 2606 OID 17978)
-- Name: cart_item cart_item_unique_game; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cart_item
    ADD CONSTRAINT cart_item_unique_game UNIQUE (client_id, game_id);


--
-- TOC entry 3876 (class 2606 OID 17993)
-- Name: client_profile client_profile_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.client_profile
    ADD CONSTRAINT client_profile_pkey PRIMARY KEY (client_id);


--
-- TOC entry 3878 (class 2606 OID 18036)
-- Name: client_profile client_profile_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.client_profile
    ADD CONSTRAINT client_profile_user_id_key UNIQUE (user_id);


--
-- TOC entry 3880 (class 2606 OID 17381)
-- Name: client_profile client_profile_username_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.client_profile
    ADD CONSTRAINT client_profile_username_key UNIQUE (username);


--
-- TOC entry 3916 (class 2606 OID 18101)
-- Name: dlc_discount dlc_discount_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc_discount
    ADD CONSTRAINT dlc_discount_pkey PRIMARY KEY (dlc_discount_id);


--
-- TOC entry 3910 (class 2606 OID 18085)
-- Name: dlc dlc_game_id_title_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc
    ADD CONSTRAINT dlc_game_id_title_key UNIQUE (game_id, title);


--
-- TOC entry 3922 (class 2606 OID 17618)
-- Name: dlc_key dlc_key_key_value_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc_key
    ADD CONSTRAINT dlc_key_key_value_key UNIQUE (key_value);


--
-- TOC entry 3924 (class 2606 OID 18123)
-- Name: dlc_key dlc_key_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc_key
    ADD CONSTRAINT dlc_key_pkey PRIMARY KEY (dlc_key_id);


--
-- TOC entry 3912 (class 2606 OID 18053)
-- Name: dlc dlc_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc
    ADD CONSTRAINT dlc_pkey PRIMARY KEY (dlc_id);


--
-- TOC entry 3882 (class 2606 OID 18148)
-- Name: employee_profile employee_profile_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.employee_profile
    ADD CONSTRAINT employee_profile_pkey PRIMARY KEY (employee_id);


--
-- TOC entry 3884 (class 2606 OID 18163)
-- Name: employee_profile employee_profile_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.employee_profile
    ADD CONSTRAINT employee_profile_user_id_key UNIQUE (user_id);


--
-- TOC entry 3908 (class 2606 OID 18238)
-- Name: game_discount game_discount_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_discount
    ADD CONSTRAINT game_discount_pkey PRIMARY KEY (discount_id);


--
-- TOC entry 3902 (class 2606 OID 18281)
-- Name: game_genre game_genre_game_id_genre_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_genre
    ADD CONSTRAINT game_genre_game_id_genre_id_key UNIQUE (game_id, genre_id);


--
-- TOC entry 3904 (class 2606 OID 18260)
-- Name: game_genre game_genre_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_genre
    ADD CONSTRAINT game_genre_pkey PRIMARY KEY (game_genre_id);


--
-- TOC entry 3918 (class 2606 OID 17595)
-- Name: game_key game_key_key_value_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_key
    ADD CONSTRAINT game_key_key_value_key UNIQUE (key_value);


--
-- TOC entry 3920 (class 2606 OID 18295)
-- Name: game_key game_key_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_key
    ADD CONSTRAINT game_key_pkey PRIMARY KEY (game_key_id);


--
-- TOC entry 3898 (class 2606 OID 18177)
-- Name: game game_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game
    ADD CONSTRAINT game_pkey PRIMARY KEY (game_id);


--
-- TOC entry 3900 (class 2606 OID 17471)
-- Name: game game_title_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game
    ADD CONSTRAINT game_title_key UNIQUE (title);


--
-- TOC entry 3894 (class 2606 OID 17448)
-- Name: genre genre_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.genre
    ADD CONSTRAINT genre_name_key UNIQUE (name);


--
-- TOC entry 3896 (class 2606 OID 18320)
-- Name: genre genre_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.genre
    ADD CONSTRAINT genre_pkey PRIMARY KEY (genre_id);


--
-- TOC entry 3928 (class 2606 OID 18334)
-- Name: order_item order_item_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.order_item
    ADD CONSTRAINT order_item_pkey PRIMARY KEY (order_item_id);


--
-- TOC entry 3926 (class 2606 OID 18372)
-- Name: orders orders_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.orders
    ADD CONSTRAINT orders_pkey PRIMARY KEY (order_id);


--
-- TOC entry 3930 (class 2606 OID 18400)
-- Name: payment payment_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment
    ADD CONSTRAINT payment_pkey PRIMARY KEY (payment_id);


--
-- TOC entry 3886 (class 2606 OID 17431)
-- Name: publisher publisher_email_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.publisher
    ADD CONSTRAINT publisher_email_key UNIQUE (email);


--
-- TOC entry 3888 (class 2606 OID 17429)
-- Name: publisher publisher_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.publisher
    ADD CONSTRAINT publisher_name_key UNIQUE (name);


--
-- TOC entry 3890 (class 2606 OID 18418)
-- Name: publisher publisher_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.publisher
    ADD CONSTRAINT publisher_pkey PRIMARY KEY (publisher_id);


--
-- TOC entry 3892 (class 2606 OID 18435)
-- Name: publisher publisher_website_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.publisher
    ADD CONSTRAINT publisher_website_key UNIQUE (website);


--
-- TOC entry 3932 (class 2606 OID 18472)
-- Name: review review_client_id_game_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT review_client_id_game_id_key UNIQUE (client_id, game_id);


--
-- TOC entry 3934 (class 2606 OID 18447)
-- Name: review review_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT review_pkey PRIMARY KEY (review_id);


--
-- TOC entry 3906 (class 2606 OID 18510)
-- Name: game_genre uk7eyy7bl14qosnqgqfgf4e8f0q; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_genre
    ADD CONSTRAINT uk7eyy7bl14qosnqgqfgf4e8f0q UNIQUE (game_id, genre_id);


--
-- TOC entry 3914 (class 2606 OID 18508)
-- Name: dlc ukhq74wo8dujivgp8xi711v5owl; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc
    ADD CONSTRAINT ukhq74wo8dujivgp8xi711v5owl UNIQUE (game_id, title);


--
-- TOC entry 3936 (class 2606 OID 18512)
-- Name: review ukqcs0219erh77isxo3vvrbf8pj; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT ukqcs0219erh77isxo3vvrbf8pj UNIQUE (client_id, game_id);


--
-- TOC entry 3872 (class 2606 OID 17359)
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- TOC entry 3874 (class 2606 OID 18488)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (user_id);


--
-- TOC entry 3963 (class 2620 OID 17871)
-- Name: order_item trg_mark_key_as_sold; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_mark_key_as_sold AFTER INSERT ON public.order_item FOR EACH ROW EXECUTE FUNCTION public.mark_key_as_sold();


--
-- TOC entry 3960 (class 2606 OID 18005)
-- Name: cart_item cart_item_client_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cart_item
    ADD CONSTRAINT cart_item_client_id_fkey FOREIGN KEY (client_id) REFERENCES public.client_profile(client_id) ON DELETE CASCADE;


--
-- TOC entry 3961 (class 2606 OID 18065)
-- Name: cart_item cart_item_dlc_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cart_item
    ADD CONSTRAINT cart_item_dlc_id_fkey FOREIGN KEY (dlc_id) REFERENCES public.dlc(dlc_id) ON DELETE CASCADE;


--
-- TOC entry 3962 (class 2606 OID 18199)
-- Name: cart_item cart_item_game_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cart_item
    ADD CONSTRAINT cart_item_game_id_fkey FOREIGN KEY (game_id) REFERENCES public.game(game_id) ON DELETE CASCADE;


--
-- TOC entry 3943 (class 2606 OID 18490)
-- Name: client_profile client_profile_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.client_profile
    ADD CONSTRAINT client_profile_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- TOC entry 3950 (class 2606 OID 18110)
-- Name: dlc_discount dlc_discount_dlc_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc_discount
    ADD CONSTRAINT dlc_discount_dlc_id_fkey FOREIGN KEY (dlc_id) REFERENCES public.dlc(dlc_id) ON DELETE CASCADE;


--
-- TOC entry 3949 (class 2606 OID 18204)
-- Name: dlc dlc_game_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc
    ADD CONSTRAINT dlc_game_id_fkey FOREIGN KEY (game_id) REFERENCES public.game(game_id) ON DELETE CASCADE;


--
-- TOC entry 3952 (class 2606 OID 18136)
-- Name: dlc_key dlc_key_dlc_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.dlc_key
    ADD CONSTRAINT dlc_key_dlc_id_fkey FOREIGN KEY (dlc_id) REFERENCES public.dlc(dlc_id) ON DELETE RESTRICT;


--
-- TOC entry 3944 (class 2606 OID 18495)
-- Name: employee_profile employee_profile_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.employee_profile
    ADD CONSTRAINT employee_profile_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- TOC entry 3948 (class 2606 OID 18247)
-- Name: game_discount game_discount_game_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_discount
    ADD CONSTRAINT game_discount_game_id_fkey FOREIGN KEY (game_id) REFERENCES public.game(game_id) ON DELETE CASCADE;


--
-- TOC entry 3946 (class 2606 OID 18270)
-- Name: game_genre game_genre_game_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_genre
    ADD CONSTRAINT game_genre_game_id_fkey FOREIGN KEY (game_id) REFERENCES public.game(game_id) ON DELETE CASCADE;


--
-- TOC entry 3947 (class 2606 OID 18322)
-- Name: game_genre game_genre_genre_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_genre
    ADD CONSTRAINT game_genre_genre_id_fkey FOREIGN KEY (genre_id) REFERENCES public.genre(genre_id) ON DELETE RESTRICT;


--
-- TOC entry 3951 (class 2606 OID 18308)
-- Name: game_key game_key_game_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game_key
    ADD CONSTRAINT game_key_game_id_fkey FOREIGN KEY (game_id) REFERENCES public.game(game_id) ON DELETE RESTRICT;


--
-- TOC entry 3945 (class 2606 OID 18420)
-- Name: game game_publisher_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.game
    ADD CONSTRAINT game_publisher_id_fkey FOREIGN KEY (publisher_id) REFERENCES public.publisher(publisher_id) ON DELETE RESTRICT;


--
-- TOC entry 3954 (class 2606 OID 18341)
-- Name: order_item order_item_dlc_key_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.order_item
    ADD CONSTRAINT order_item_dlc_key_id_fkey FOREIGN KEY (dlc_key_id) REFERENCES public.dlc_key(dlc_key_id) ON DELETE RESTRICT;


--
-- TOC entry 3955 (class 2606 OID 18350)
-- Name: order_item order_item_game_key_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.order_item
    ADD CONSTRAINT order_item_game_key_id_fkey FOREIGN KEY (game_key_id) REFERENCES public.game_key(game_key_id) ON DELETE RESTRICT;


--
-- TOC entry 3956 (class 2606 OID 18379)
-- Name: order_item order_item_order_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.order_item
    ADD CONSTRAINT order_item_order_id_fkey FOREIGN KEY (order_id) REFERENCES public.orders(order_id) ON DELETE CASCADE;


--
-- TOC entry 3953 (class 2606 OID 18389)
-- Name: orders orders_client_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.orders
    ADD CONSTRAINT orders_client_id_fkey FOREIGN KEY (client_id) REFERENCES public.client_profile(client_id) ON DELETE RESTRICT;


--
-- TOC entry 3957 (class 2606 OID 18407)
-- Name: payment payment_order_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment
    ADD CONSTRAINT payment_order_id_fkey FOREIGN KEY (order_id) REFERENCES public.orders(order_id) ON DELETE RESTRICT;


--
-- TOC entry 3958 (class 2606 OID 18459)
-- Name: review review_client_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT review_client_id_fkey FOREIGN KEY (client_id) REFERENCES public.client_profile(client_id) ON DELETE CASCADE;


--
-- TOC entry 3959 (class 2606 OID 18474)
-- Name: review review_game_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.review
    ADD CONSTRAINT review_game_id_fkey FOREIGN KEY (game_id) REFERENCES public.game(game_id) ON DELETE CASCADE;


--
-- TOC entry 4150 (class 0 OID 0)
-- Dependencies: 5
-- Name: SCHEMA public; Type: ACL; Schema: -; Owner: pg_database_owner
--

GRANT USAGE ON SCHEMA public TO client_role;
GRANT USAGE ON SCHEMA public TO admin_role;
GRANT USAGE ON SCHEMA public TO support_role;


--
-- TOC entry 4151 (class 0 OID 0)
-- Dependencies: 252
-- Name: TABLE cart_item; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.cart_item TO admin_role;


--
-- TOC entry 4153 (class 0 OID 0)
-- Dependencies: 251
-- Name: SEQUENCE cart_item_cart_item_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.cart_item_cart_item_id_seq TO admin_role;


--
-- TOC entry 4154 (class 0 OID 0)
-- Dependencies: 222
-- Name: TABLE client_profile; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,UPDATE ON TABLE public.client_profile TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.client_profile TO admin_role;
GRANT SELECT,UPDATE ON TABLE public.client_profile TO support_role;


--
-- TOC entry 4156 (class 0 OID 0)
-- Dependencies: 221
-- Name: SEQUENCE client_profile_client_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.client_profile_client_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.client_profile_client_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.client_profile_client_id_seq TO support_role;


--
-- TOC entry 4157 (class 0 OID 0)
-- Dependencies: 236
-- Name: TABLE dlc; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.dlc TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.dlc TO admin_role;
GRANT SELECT ON TABLE public.dlc TO support_role;


--
-- TOC entry 4158 (class 0 OID 0)
-- Dependencies: 238
-- Name: TABLE dlc_discount; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.dlc_discount TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.dlc_discount TO admin_role;
GRANT SELECT ON TABLE public.dlc_discount TO support_role;


--
-- TOC entry 4160 (class 0 OID 0)
-- Dependencies: 237
-- Name: SEQUENCE dlc_discount_dlc_discount_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.dlc_discount_dlc_discount_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.dlc_discount_dlc_discount_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.dlc_discount_dlc_discount_id_seq TO support_role;


--
-- TOC entry 4162 (class 0 OID 0)
-- Dependencies: 235
-- Name: SEQUENCE dlc_dlc_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.dlc_dlc_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.dlc_dlc_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.dlc_dlc_id_seq TO support_role;


--
-- TOC entry 4163 (class 0 OID 0)
-- Dependencies: 242
-- Name: TABLE dlc_key; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.dlc_key TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.dlc_key TO admin_role;
GRANT SELECT ON TABLE public.dlc_key TO support_role;


--
-- TOC entry 4165 (class 0 OID 0)
-- Dependencies: 241
-- Name: SEQUENCE dlc_key_dlc_key_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.dlc_key_dlc_key_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.dlc_key_dlc_key_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.dlc_key_dlc_key_id_seq TO support_role;


--
-- TOC entry 4166 (class 0 OID 0)
-- Dependencies: 224
-- Name: TABLE employee_profile; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.employee_profile TO admin_role;
GRANT SELECT ON TABLE public.employee_profile TO support_role;


--
-- TOC entry 4168 (class 0 OID 0)
-- Dependencies: 223
-- Name: SEQUENCE employee_profile_employee_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.employee_profile_employee_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.employee_profile_employee_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.employee_profile_employee_id_seq TO support_role;


--
-- TOC entry 4169 (class 0 OID 0)
-- Dependencies: 230
-- Name: TABLE game; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.game TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.game TO admin_role;
GRANT SELECT ON TABLE public.game TO support_role;


--
-- TOC entry 4170 (class 0 OID 0)
-- Dependencies: 234
-- Name: TABLE game_discount; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.game_discount TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.game_discount TO admin_role;
GRANT SELECT ON TABLE public.game_discount TO support_role;


--
-- TOC entry 4172 (class 0 OID 0)
-- Dependencies: 233
-- Name: SEQUENCE game_discount_discount_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.game_discount_discount_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.game_discount_discount_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.game_discount_discount_id_seq TO support_role;


--
-- TOC entry 4174 (class 0 OID 0)
-- Dependencies: 229
-- Name: SEQUENCE game_game_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.game_game_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.game_game_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.game_game_id_seq TO support_role;


--
-- TOC entry 4175 (class 0 OID 0)
-- Dependencies: 232
-- Name: TABLE game_genre; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.game_genre TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.game_genre TO admin_role;
GRANT SELECT ON TABLE public.game_genre TO support_role;


--
-- TOC entry 4177 (class 0 OID 0)
-- Dependencies: 231
-- Name: SEQUENCE game_genre_game_genre_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.game_genre_game_genre_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.game_genre_game_genre_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.game_genre_game_genre_id_seq TO support_role;


--
-- TOC entry 4178 (class 0 OID 0)
-- Dependencies: 240
-- Name: TABLE game_key; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.game_key TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.game_key TO admin_role;
GRANT SELECT ON TABLE public.game_key TO support_role;


--
-- TOC entry 4180 (class 0 OID 0)
-- Dependencies: 239
-- Name: SEQUENCE game_key_game_key_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.game_key_game_key_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.game_key_game_key_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.game_key_game_key_id_seq TO support_role;


--
-- TOC entry 4181 (class 0 OID 0)
-- Dependencies: 228
-- Name: TABLE genre; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.genre TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.genre TO admin_role;
GRANT SELECT ON TABLE public.genre TO support_role;


--
-- TOC entry 4183 (class 0 OID 0)
-- Dependencies: 227
-- Name: SEQUENCE genre_genre_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.genre_genre_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.genre_genre_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.genre_genre_id_seq TO support_role;


--
-- TOC entry 4184 (class 0 OID 0)
-- Dependencies: 246
-- Name: TABLE order_item; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,INSERT ON TABLE public.order_item TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.order_item TO admin_role;
GRANT SELECT ON TABLE public.order_item TO support_role;


--
-- TOC entry 4186 (class 0 OID 0)
-- Dependencies: 245
-- Name: SEQUENCE order_item_order_item_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.order_item_order_item_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.order_item_order_item_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.order_item_order_item_id_seq TO support_role;


--
-- TOC entry 4187 (class 0 OID 0)
-- Dependencies: 244
-- Name: TABLE orders; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,INSERT ON TABLE public.orders TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.orders TO admin_role;
GRANT SELECT,UPDATE ON TABLE public.orders TO support_role;


--
-- TOC entry 4189 (class 0 OID 0)
-- Dependencies: 243
-- Name: SEQUENCE orders_order_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.orders_order_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.orders_order_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.orders_order_id_seq TO support_role;


--
-- TOC entry 4190 (class 0 OID 0)
-- Dependencies: 248
-- Name: TABLE payment; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,INSERT ON TABLE public.payment TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.payment TO admin_role;
GRANT SELECT ON TABLE public.payment TO support_role;


--
-- TOC entry 4192 (class 0 OID 0)
-- Dependencies: 247
-- Name: SEQUENCE payment_payment_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.payment_payment_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.payment_payment_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.payment_payment_id_seq TO support_role;


--
-- TOC entry 4193 (class 0 OID 0)
-- Dependencies: 226
-- Name: TABLE publisher; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT ON TABLE public.publisher TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.publisher TO admin_role;
GRANT SELECT ON TABLE public.publisher TO support_role;


--
-- TOC entry 4195 (class 0 OID 0)
-- Dependencies: 225
-- Name: SEQUENCE publisher_publisher_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.publisher_publisher_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.publisher_publisher_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.publisher_publisher_id_seq TO support_role;


--
-- TOC entry 4196 (class 0 OID 0)
-- Dependencies: 250
-- Name: TABLE review; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.review TO client_role;
GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.review TO admin_role;
GRANT SELECT ON TABLE public.review TO support_role;


--
-- TOC entry 4198 (class 0 OID 0)
-- Dependencies: 249
-- Name: SEQUENCE review_review_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.review_review_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.review_review_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.review_review_id_seq TO support_role;


--
-- TOC entry 4199 (class 0 OID 0)
-- Dependencies: 220
-- Name: TABLE users; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,INSERT,DELETE,UPDATE ON TABLE public.users TO admin_role;


--
-- TOC entry 4201 (class 0 OID 0)
-- Dependencies: 219
-- Name: SEQUENCE users_user_id_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.users_user_id_seq TO client_role;
GRANT ALL ON SEQUENCE public.users_user_id_seq TO admin_role;
GRANT SELECT,USAGE ON SEQUENCE public.users_user_id_seq TO support_role;


--
-- TOC entry 2161 (class 826 OID 17877)
-- Name: DEFAULT PRIVILEGES FOR SEQUENCES; Type: DEFAULT ACL; Schema: public; Owner: postgres
--

ALTER DEFAULT PRIVILEGES FOR ROLE postgres IN SCHEMA public GRANT ALL ON SEQUENCES TO admin_role;


--
-- TOC entry 2160 (class 826 OID 17876)
-- Name: DEFAULT PRIVILEGES FOR TABLES; Type: DEFAULT ACL; Schema: public; Owner: postgres
--

ALTER DEFAULT PRIVILEGES FOR ROLE postgres IN SCHEMA public GRANT SELECT,INSERT,DELETE,UPDATE ON TABLES TO admin_role;


-- Completed on 2026-06-15 14:04:34 EEST

--
-- PostgreSQL database dump complete
--

\unrestrict oQ1zIKicFgfLxIjsfeqMwOIKE9Oc644TzeWrJppmuDnFKKkea3vADfgZVzEvZdi

