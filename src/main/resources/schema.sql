CREATE TABLE IF NOT EXISTS cmcm20 (
   user_id                     int,
   user_name                   varchar(100)    DEFAULT NULL,
   password                    varchar(150)    DEFAULT NULL,
   user_shubetsu               smallint        DEFAULT 1,
   eigyousho_id                int             DEFAULT NULL,
   kojin_jouhou_chouhyou       varchar(2)      DEFAULT '0',
   seikyuu_chouhyou            varchar(2)      DEFAULT '0',
   caremanager_id              int             DEFAULT NULL,
   caremanager_shubetsu        varchar(2)      DEFAULT '0',
   shiyou_kinou                varchar(2)      DEFAULT NULL,
   barcode_password            varchar(100)    DEFAULT NULL,
   creation_time               TIMESTAMP(0)    NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
   modification_time           TIMESTAMP(0)    NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
   mukou_flag                  varchar(2)      DEFAULT '0',
   user_name_text              varchar(100)    DEFAULT NULL,
   password_henkou_date        date            DEFAULT '2021-11-01',
   niyouso_ninshou_riyou_flag  int             DEFAULT 0,
   CONSTRAINT PK_CMCM20 PRIMARY KEY (user_id),
   CONSTRAINT INDEX01 UNIQUE INDEX (user_name)
) COMMENT='ログインユーザ';

CREATE TABLE IF NOT EXISTS cmcm23 (
   user_id             int,
   gyoumu_menu_id      varchar(10),
   torihiki_id         varchar(10),
   gyoumu_name         varchar(100)    DEFAULT NULL,
   kinou_name          varchar(100)    DEFAULT NULL,
   tree_tooltip        varchar(100)    DEFAULT NULL,
   icon_name           varchar(100)    DEFAULT NULL,
   button_color        varchar(10)     DEFAULT NULL,
   junjo               int             DEFAULT NULL,
   creation_time       TIMESTAMP(0)    NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
   modification_time   TIMESTAMP(0)    NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
   CONSTRAINT PK_CMCM23 PRIMARY KEY (user_id,gyoumu_menu_id,torihiki_id)
) COMMENT='お気に入り';
