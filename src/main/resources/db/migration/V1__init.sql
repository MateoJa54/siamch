create table if not exists stations (
  id varchar(50) primary key,
  name varchar(120) not null,
  location varchar(200)
);

create table if not exists sensors (
  id varchar(50) primary key,
  station_id varchar(50) not null references stations(id),
  type varchar(50) not null,
  unit varchar(20) not null
);

create table if not exists measurements (
  id varchar(50) primary key,
  station_id varchar(50) not null references stations(id),
  sensor_id varchar(50) not null references sensors(id),
  parameter varchar(50) not null,
  value double precision not null,
  ts bigint not null
);

create table if not exists alerts (
  id varchar(50) primary key,
  station_id varchar(50) not null references stations(id),
  parameter varchar(50) not null,
  severity varchar(20) not null,
  message varchar(250) not null,
  ts bigint not null,
  status varchar(20) not null
);

create table if not exists station_parameter_strategy (
  station_id varchar(50) not null references stations(id),
  parameter varchar(50) not null,
  strategy varchar(50) not null,
  cfg jsonb,
  primary key (station_id, parameter)
);

create table if not exists command_audit (
  id bigserial primary key,
  command_name varchar(120) not null,
  actor_id varchar(80) not null,
  payload text,
  success boolean not null,
  ts bigint not null
);
