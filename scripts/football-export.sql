COPY (
WITH career_base AS (
  SELECT * FROM read_parquet('data/import/openfootballbase/career/*.parquet')
  WHERE player_qid IS NOT NULL AND source_lang='en' AND club_name IS NOT NULL AND trim(club_name)<>''
), career_stats AS (
  SELECT player_qid,any_value(player) display_name,count(*) career_count,sum(coalesce(apps,0)) club_apps,
         max(CASE WHEN end_year IS NULL THEN 1 ELSE 0 END) still_active
  FROM career_base GROUP BY player_qid HAVING count(*)>=2
), national_stats AS (
  SELECT player_qid,sum(coalesce(caps,0)) caps,first(team_name ORDER BY seq) nationality
  FROM read_parquet('data/import/openfootballbase/national/*.parquet') GROUP BY player_qid
), selected AS (
  SELECT s.*,coalesce(n.caps,0) caps,n.nationality,
         row_number() OVER(ORDER BY coalesce(n.caps,0)*12+s.club_apps DESC,s.career_count DESC,s.display_name) popularity_rank
  FROM career_stats s LEFT JOIN national_stats n USING(player_qid)
  QUALIFY popularity_rank<=650 OR s.player_qid IN ('Q39444','Q531814','Q20110','Q483027','Q129700','Q180993','Q483846')
), profiles AS (SELECT * FROM read_parquet('data/import/openfootballbase/player_profile/*.parquet')),
births AS (SELECT * FROM read_parquet('data/import/openfootballbase/birth/*.parquet')),
clubs AS (SELECT * FROM read_parquet('data/import/openfootballbase/club/*.parquet'))
SELECT s.player_qid externalId,
       coalesce(nullif(p.full_name,''),s.display_name) fullName,
       s.display_name displayName,
       CASE WHEN strpos(reverse(s.display_name),' ')>0 THEN reverse(split_part(reverse(s.display_name),' ',1)) ELSE s.display_name END surname,
       b.birth_date birthDate,
       s.nationality,
       s.still_active=1 activePlayer,
       (s.still_active=0 AND try_cast(substr(b.birth_date,1,4) AS INTEGER)<1988) legend,
       CASE WHEN s.popularity_rank<=120 THEN 'EASY' WHEN s.popularity_rank<=320 THEN 'MEDIUM' WHEN s.popularity_rank<=520 THEN 'HARD' ELSE 'EXPERT' END difficulty,
       'OpenFootballBase Data 1.26.0' sourceName,
       'https://en.wikipedia.org/wiki/'||replace(any_value(c.source_title),' ','_') sourceUrl,
       list(struct_pack(
         clubExternalId:=coalesce(c.club_qid,'title-'||md5(lower(c.club_name))),
         clubName:=c.club_name,
         officialName:=coalesce(nullif(cm.name_en,''),nullif(cm.name_local,''),c.club_name),
         country:=cm.country,
         league:=cm.league,
         startYear:=c.start_year,endYear:=c.end_year,sequenceNumber:=c.seq,loan:=coalesce(c.loan,false),
         reserveTeam:=(lower(c.club_name) LIKE '% b' OR lower(c.club_name) LIKE '% reserves'),
         appearances:=c.apps,goals:=c.goals,
         sourceUrl:='https://en.wikipedia.org/wiki/'||replace(c.source_title,' ','_')||'?oldid='||cast(c.source_revid AS VARCHAR)
       ) ORDER BY c.seq) careers
FROM selected s JOIN career_base c USING(player_qid)
LEFT JOIN profiles p USING(player_qid) LEFT JOIN births b USING(player_qid) LEFT JOIN clubs cm ON cm.wikidata_qid=c.club_qid
GROUP BY s.player_qid,s.display_name,p.full_name,b.birth_date,s.nationality,s.still_active,s.popularity_rank
ORDER BY s.popularity_rank
) TO 'backend/src/main/resources/data/football-seed.json' (FORMAT JSON, ARRAY true);

COPY (
WITH wanted AS (
  SELECT u.unnest.clubExternalId external_id,count(*) appearances
  FROM read_json_auto('backend/src/main/resources/data/football-seed.json') p,unnest(p.careers) u
  GROUP BY 1
)
SELECT c.wikidata_qid externalId,coalesce(nullif(c.name_en,''),c.name_local) clubName,c.country,c.league,c.wikipedia_en_url sourceUrl,c.logo_url originalUrl,c.logo_commons_url attributionUrl,c.logo_license license,coalesce(w.appearances,0) appearances
FROM read_parquet('data/import/openfootballbase/club/*.parquet') c LEFT JOIN wanted w ON c.wikidata_qid=w.external_id
WHERE coalesce(c.logo_url,'')<>'' AND (c.logo_license LIKE 'CC%' OR c.logo_license IN ('Public domain','PD','CC0','FAL'))
ORDER BY (w.external_id IS NOT NULL) DESC,w.appearances DESC,c.wikipedia_count DESC NULLS LAST
LIMIT 500
) TO 'data/import/openfootballbase/club-assets-source.json' (FORMAT JSON, ARRAY true);

COPY (
SELECT w.externalId,p.player displayName,p.photo_page photoPage,p.photo_url fallbackUrl
FROM read_json_auto('backend/src/main/resources/data/football-seed.json') w
JOIN read_parquet('data/import/openfootballbase/player_profile/*.parquet') p ON p.player_qid=w.externalId
WHERE coalesce(p.photo_page,'')<>'' AND coalesce(p.photo_url,'')<>''
) TO 'data/import/openfootballbase/player-assets-source.json' (FORMAT JSON, ARRAY true);
