-- 기본 클럽 시드 데이터
INSERT INTO clubs (id, name, member_count, badge) VALUES
    (gen_random_uuid(), 'Berlin City Striders', 1200, 'PRO'),
    (gen_random_uuid(), 'Midnight Mile Tokyo',   840,  ''),
    (gen_random_uuid(), 'Pacific Coast Trail',  2500, 'ELITE'),
    (gen_random_uuid(), 'Seoul Runners',         560,  ''),
    (gen_random_uuid(), 'Alpine Endurance Club', 320,  'PRO');

-- 기본 챌린지 시드 데이터
INSERT INTO challenges (id, title, description, type, target_value, unit, participant_count, badge, ends_at) VALUES
    (
        gen_random_uuid(),
        '100K 먼슬리 챌린지',
        '이달 안에 100km를 완주하세요',
        'distance',
        100,
        'KM',
        3820,
        'HOT',
        date_trunc('month', now()) + interval '1 month' - interval '1 second'
    ),
    (
        gen_random_uuid(),
        '30일 연속 달리기',
        '30일 동안 매일 달리세요',
        'streak',
        30,
        'DAYS',
        1540,
        '',
        date_trunc('month', now()) + interval '1 month' - interval '1 second'
    ),
    (
        gen_random_uuid(),
        '서울 → 부산 마라톤',
        '총 400km를 달려 가상으로 서울에서 부산까지',
        'distance',
        400,
        'KM',
        890,
        'EPIC',
        now() + interval '3 months'
    );
