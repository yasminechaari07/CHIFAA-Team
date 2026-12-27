-- CHIFAA : données fictives, ajoutées au démarrage après schema.sql :
-- fiches de la bibliothèque (M4), puis services de l'annuaire (M6, en fin de fichier).
-- Contenu fictif – non validé : aucun texte médical réel, aucune relecture par un clinicien.
-- Une ligne déjà présente n'est ni modifiée ni dupliquée. Chaque instruction se termine par ;;
-- PROVISOIRE : topic (TMP-...) à remplacer par la liste officielle (Q-08),
--              source_type (TMP-SOURCE) par une des 5 valeurs du catalogue (AT-044).

-- Fiches visibles : approuvées et non expirées.
INSERT INTO kb_items (content_id, title, topic, language, content_text, source_type, source_reference,
    evidence_level, content_version, approval_status, review_date, expiry_date, is_fictional) VALUES
('KB-0001', 'Préparer son rendez-vous', 'TMP-APPOINTMENTS', 'French',
 'Avant le rendez-vous, notez vos questions au fur et à mesure qu''elles viennent.

Le jour venu, vous pouvez commencer par la question la plus importante pour vous, et demander que l''on reformule un mot que vous n''avez pas compris.

Si vous le souhaitez, venez avec une personne de confiance et un carnet.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Expert opinion', 'v1.0', 'Clinically approved',
 date('now', '-20 days'), date('now', '-20 days', '+1 year'), 1),
('KB-0002', 'Tenir un carnet de suivi', 'TMP-DAILY_LIFE', 'French',
 'Un carnet aide à garder une trace de ce que vous vivez entre deux rendez-vous.

Quelques mots suffisent : la date, ce que vous avez ressenti, et ce que vous aimeriez dire à votre équipe soignante.

Il n''y a pas de bonne façon de faire. Écrivez quand vous en avez envie.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Low', 'v1.0', 'Clinically approved',
 date('now', '-29 days'), date('now', '-29 days', '+1 year'), 1),
('KB-0003', 'Mettre des mots sur ses émotions', 'TMP-EMOTIONS', 'French',
 'Tristesse, colère, soulagement : des émotions différentes peuvent se suivre dans une même journée.

Les nommer, à voix haute ou par écrit, peut aider à en parler avec quelqu''un.

Vous n''avez pas à rester seule avec ce que vous ressentez : l''annuaire présente des services d''écoute et de soutien.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Moderate', 'v1.0', 'Clinically approved',
 date('now', '-38 days'), date('now', '-38 days', '+1 year'), 1),
('KB-0004', 'En parler avec ses proches', 'TMP-LOVED_ONES', 'French',
 'Vous choisissez à qui vous parlez, quand, et ce que vous voulez dire.

Vos proches ne savent pas toujours comment aider. Une demande précise, comme un trajet ou un repas, est souvent plus simple pour eux.

Vous pouvez aussi dire que vous préférez ne pas en parler aujourd''hui.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Expert opinion', 'v1.0', 'Clinically approved',
 date('now', '-47 days'), date('now', '-47 days', '+1 year'), 1),
('KB-0005', 'Organiser ses documents', 'TMP-RIGHTS', 'French',
 'Gardez vos documents dans une seule pochette : ordonnances, comptes rendus, courriers.

Classez-les par date et faites une copie des plus importants.

Pour une question sur vos droits, l''annuaire permet de chercher un service juridique ou financier.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Low', 'v1.0', 'Clinically approved',
 date('now', '-56 days'), date('now', '-56 days', '+1 year'), 1),
('KB-0006', 'Fertilité : préparer mes questions', 'TMP-FERTILITY', 'French',
 'La fertilité est un sujet que vous pouvez aborder avec votre équipe soignante à tout moment.

Notez ce qui compte pour vous et les questions que vous voulez poser.

Cette fiche ne donne aucun avis médical : seule votre équipe peut répondre à votre situation.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Expert opinion', 'v1.0', 'Clinically approved',
 date('now', '-65 days'), date('now', '-65 days', '+1 year'), 1),
('KB-0007', 'Fertilité : en parler à deux', 'TMP-FERTILITY', 'French',
 'En parler avec votre partenaire peut prendre du temps.

Choisissez un moment calme et dites simplement ce que vous ressentez, sans chercher une réponse tout de suite.

Si la discussion est difficile, un professionnel peut vous accompagner.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Low', 'v1.0', 'Clinically approved',
 date('now', '-74 days'), date('now', '-74 days', '+1 year'), 1),
('KB-0008', 'الاستعداد للموعد الطبي', 'TMP-APPOINTMENTS', 'MSA',
 'قبل الموعد، دوّني أسئلتك كلما خطرت ببالك.

في يوم الموعد، يمكنك البدء بالسؤال الأهم بالنسبة إليك، وطلب إعادة شرح أي كلمة لم تفهميها.

إن رغبتِ في ذلك، اصطحبي معك شخصًا تثقين به ودفترًا صغيرًا.',
 'TMP-SOURCE', 'محتوى وهمي – غير مصادق عليه', 'Expert opinion', 'v1.0', 'Clinically approved',
 date('now', '-83 days'), date('now', '-83 days', '+1 year'), 1),
('KB-0009', 'التعبير عن المشاعر', 'TMP-EMOTIONS', 'MSA',
 'الحزن والغضب والارتياح: قد تتتابع مشاعر مختلفة في اليوم نفسه.

قد تساعدك تسميتها، بصوت عالٍ أو كتابةً، على الحديث عنها مع شخص آخر.

لست مضطرة إلى البقاء وحدك مع ما تشعرين به: يعرض الدليل خدمات للإصغاء والدعم.',
 'TMP-SOURCE', 'محتوى وهمي – غير مصادق عليه', 'Moderate', 'v1.0', 'Clinically approved',
 date('now', '-92 days'), date('now', '-92 days', '+1 year'), 1),
('KB-0010', 'الحديث مع المقرّبين', 'TMP-LOVED_ONES', 'MSA',
 'أنتِ من يختار مع من تتحدثين ومتى وماذا تقولين.

لا يعرف المقرّبون دائمًا كيف يساعدون. الطلب الواضح، مثل المرافقة أو إعداد وجبة، يكون أسهل بالنسبة إليهم.

يمكنك أيضًا أن تقولي إنك لا ترغبين في الحديث اليوم.',
 'TMP-SOURCE', 'محتوى وهمي – غير مصادق عليه', 'Low', 'v1.0', 'Clinically approved',
 date('now', '-101 days'), date('now', '-101 days', '+1 year'), 1),
('KB-0011', 'الخصوبة: تحضير أسئلتي', 'TMP-FERTILITY', 'MSA',
 'الخصوبة موضوع يمكنك طرحه على فريقك العلاجي في أي وقت.

دوّني ما يهمّك والأسئلة التي تريدين طرحها.

لا تقدّم هذه البطاقة أي رأي طبي: فريقك وحده يمكنه الإجابة عن حالتك.',
 'TMP-SOURCE', 'محتوى وهمي – غير مصادق عليه', 'Expert opinion', 'v1.0', 'Clinically approved',
 date('now', '-110 days'), date('now', '-110 days', '+1 year'), 1),
('KB-0012', 'كرّاسة صغيرة تعاونك', 'TMP-DAILY_LIFE', 'Darija',
 'كرّاسة صغيرة تنجّم تعاونك باش ما تنسايش شنوة حسّيت بين موعد وموعد.

كلمتين يكفيو: التاريخ، شنوة حسّيت، وشنوة تحبّي تقولي للفريق متاعك.

اكتبي وقت اللي تحبّي، على راحتك.',
 'TMP-SOURCE', 'محتوى وهمي – غير مصادق عليه', 'Low', 'v1.0', 'Clinically approved',
 date('now', '-119 days'), date('now', '-119 days', '+1 year'), 1)
ON CONFLICT (content_id) DO NOTHING;;

-- Ces trois fiches (brouillon, expirée, retirée) ne doivent JAMAIS être visibles.
INSERT INTO kb_items (content_id, title, topic, language, content_text, source_type, source_reference,
    evidence_level, content_version, approval_status, review_date, expiry_date, is_fictional) VALUES
('KB-0013', 'Brouillon de démonstration', 'TMP-DAILY_LIFE', 'French',
 'Fiche en cours d''écriture.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Low', 'v1.0', 'Draft',
 date('now', '-1 months'), date('now', '+11 months'), 1),
('KB-0014', 'Fiche expirée de démonstration', 'TMP-RIGHTS', 'French',
 'Fiche à relire.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Low', 'v1.0', 'Clinically approved',
 date('now', '-13 months'), date('now', '-1 months'), 1),
('KB-0015', 'Fiche retirée de démonstration', 'TMP-EMOTIONS', 'French',
 'Fiche retirée.',
 'TMP-SOURCE', 'Contenu fictif – non validé', 'Low', 'v1.0', 'Retired',
 date('now', '-6 months'), date('now', '+6 months'), 1)
ON CONFLICT (content_id) DO NOTHING;;

-- Annuaire (M6) : services TEST. Aucun vrai service, aucune vraie adresse, aucun vrai numéro.
-- À RETIRER avant toute vraie utilisation. ORG-001 et suivants restent libres pour les vrais services.
-- PROVISOIRE : service_type reprend les 9 types de schema.sql, à confirmer avec le catalogue (AT-032).
-- verified_date est fictive (colonne obligatoire) ; verification_method reste NULL : rien n'a été vérifié.
INSERT INTO organisations (org_id, org_name, service_type, governorate, contact_phone, address, cost,
    verified_date, verification_method) VALUES
('ORG-901', 'TEST - Service oncologie 1', 'oncologie', 'TN-11', '00000000', 'TEST - adresse fictive 1', 'Free',
 date('now', '-10 days'), NULL),
('ORG-902', 'TEST - Service psychologique 2', 'psychologique', 'TN-11', '00000000', 'TEST - adresse fictive 2', 'Free',
 date('now', '-20 days'), NULL),
('ORG-903', 'TEST - Service transport 3', 'transport', 'TN-11', '00000000', 'TEST - adresse fictive 3', 'Paid',
 date('now', '-30 days'), NULL),
('ORG-904', 'TEST - Service psychologique 4', 'psychologique', 'TN-61', '00000000', 'TEST - adresse fictive 4', 'Paid',
 date('now', '-40 days'), NULL),
('ORG-905', 'TEST - Service oncologie 5', 'oncologie', 'TN-61', '00000000', 'TEST - adresse fictive 5', 'Covered by CNAM',
 date('now', '-50 days'), NULL),
('ORG-906', 'TEST - Service juridique 6', 'juridique', 'TN-51', '00000000', 'TEST - adresse fictive 6', 'Free',
 date('now', '-60 days'), NULL),
('ORG-907', 'TEST - Service fertilité 7', 'fertilité', 'TN-51', '00000000', 'TEST - adresse fictive 7', 'Paid',
 date('now', '-70 days'), NULL),
('ORG-908', 'TEST - Service financier 8', 'financier', 'TN-23', '00000000', 'TEST - adresse fictive 8', 'Free',
 date('now', '-80 days'), NULL),
('ORG-909', 'TEST - Service pairs 9', 'pairs', 'TN-81', '00000000', 'TEST - adresse fictive 9', 'Free',
 date('now', '-90 days'), NULL),
('ORG-910', 'TEST - Service prothèses et perruques 10', 'prothèses et perruques', 'TN-61', '00000000', 'TEST - adresse fictive 10', 'Paid',
 date('now', '-100 days'), NULL),
('ORG-911', 'TEST - Service aide CNAM 11', 'aide CNAM', 'TN-33', '00000000', 'TEST - adresse fictive 11', 'Free',
 date('now', '-110 days'), NULL),
('ORG-912', 'TEST - Service psychologique 12', 'psychologique', 'TN-71', NULL, NULL, 'Unknown',
 date('now', '-400 days'), NULL)
ON CONFLICT (org_id) DO NOTHING;;

-- ORG-912 n'a ni numéro, ni adresse, ni langue : il sert à tester les champs vides.
INSERT INTO organisation_languages (org_id, language) VALUES
('ORG-901', 'Darija'),
('ORG-901', 'French'),
('ORG-902', 'Darija'),
('ORG-902', 'French'),
('ORG-902', 'MSA'),
('ORG-903', 'Darija'),
('ORG-904', 'Darija'),
('ORG-904', 'French'),
('ORG-905', 'Darija'),
('ORG-905', 'MSA'),
('ORG-906', 'French'),
('ORG-906', 'MSA'),
('ORG-907', 'Darija'),
('ORG-907', 'French'),
('ORG-908', 'Darija'),
('ORG-908', 'French'),
('ORG-909', 'Darija'),
('ORG-910', 'Darija'),
('ORG-910', 'French'),
('ORG-911', 'Darija'),
('ORG-911', 'French'),
('ORG-911', 'MSA')
ON CONFLICT (org_id, language) DO NOTHING;;

-- Back-office : données TEST, pour essayer les espaces du personnel. À RETIRER avant toute vraie
-- utilisation. Aucune ne désigne une utilisatrice (user_pid vide).
INSERT INTO game_modules (module_id, title, topic, active) VALUES
('GM-01', 'TEST - Préparer son rendez-vous', 'TMP-APPOINTMENTS', 1),
('GM-02', 'TEST - Reconnaître ses émotions', 'TMP-EMOTIONS', 1),
('GM-03', 'TEST - Module désactivé', 'TMP-RIGHTS', 0)
ON CONFLICT (module_id) DO NOTHING;;

INSERT INTO safety_events (event_id, trigger_type, severity, event_status, flagged_at) VALUES
('TEST-EVENT-1', 'TEST - déclencheur fictif', 'Medium', 'Open', strftime('%Y-%m-%dT%H:%M:%SZ', 'now', '-3 days')),
('TEST-EVENT-2', 'TEST - déclencheur fictif', 'Critical', 'Open', strftime('%Y-%m-%dT%H:%M:%SZ', 'now', '-2 hours')),
('TEST-EVENT-3', 'TEST - déclencheur fictif', 'Low', 'Open', strftime('%Y-%m-%dT%H:%M:%SZ', 'now', '-5 days'))
ON CONFLICT (event_id) DO NOTHING;;

INSERT INTO data_requests (request_id, record_type, received_at, closed_at, outcome) VALUES
('REQ-901', 'Access request', strftime('%Y-%m-%dT%H:%M:%SZ', 'now', '-4 days'), NULL, NULL),
('REQ-902', 'Rectification', strftime('%Y-%m-%dT%H:%M:%SZ', 'now', '-20 days'),
 strftime('%Y-%m-%dT%H:%M:%SZ', 'now', '-15 days'), 'TEST - demande fictive traitée')
ON CONFLICT (request_id) DO NOTHING;;

-- Statistiques (B7) : 24 utilisatrices TEST, sans identité ni téléphone (connexion impossible). Sans elles,
-- presque tous les groupes ont moins de 5 personnes et sont masqués. À RETIRER avec les données ci-dessus, puis :
-- DELETE FROM users WHERE user_pid LIKE 'TEST-USER-%'
INSERT INTO users (user_pid, age_band, governorate, preferred_language, age_confirmed_18plus) VALUES
('TEST-USER-01', '40–49', 'TN-11', 'Darija', 1),
('TEST-USER-02', '40–49', 'TN-61', 'French', 1),
('TEST-USER-03', '40–49', 'TN-51', 'Darija', 1),
('TEST-USER-04', '40–49', 'TN-11', 'MSA', 1),
('TEST-USER-05', '40–49', 'TN-61', 'Darija', 1),
('TEST-USER-06', '40–49', 'TN-11', 'French', 1),
('TEST-USER-07', '40–49', 'TN-51', 'Darija', 1),
('TEST-USER-08', '40–49', 'TN-21', 'Darija', 1),
('TEST-USER-09', '50–59', 'TN-11', 'Mixed', 1),
('TEST-USER-10', '50–59', 'TN-61', 'French', 1),
('TEST-USER-11', '50–59', 'TN-51', 'Darija', 1),
('TEST-USER-12', '50–59', 'TN-11', 'Darija', 1),
('TEST-USER-13', '50–59', 'TN-71', 'French', 1),
('TEST-USER-14', '50–59', 'TN-61', 'Darija', 1),
('TEST-USER-15', '30–39', 'TN-11', 'Darija', 1),
('TEST-USER-16', '30–39', 'TN-51', 'MSA', 1),
('TEST-USER-17', '30–39', 'TN-61', 'French', 1),
('TEST-USER-18', '30–39', 'TN-11', 'Darija', 1),
('TEST-USER-19', '30–39', 'TN-23', 'Darija', 1),
('TEST-USER-20', '60+', 'TN-61', 'French', 1),
('TEST-USER-21', '60+', 'TN-51', 'Mixed', 1),
('TEST-USER-22', '60+', 'TN-11', 'Darija', 1),
('TEST-USER-23', '18–29', 'TN-33', 'French', 1),
('TEST-USER-24', '18–29', 'TN-82', 'MSA', 1)
ON CONFLICT (user_pid) DO NOTHING;;
