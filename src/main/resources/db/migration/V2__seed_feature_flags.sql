INSERT INTO feature_flags (flag_key, name, description, enabled, rollout_percentage)
VALUES
    ('new-checkout', 'New Checkout Flow',
     'Fully released redesign of the checkout experience.', TRUE, 100),
    ('beta-search', 'Beta Search Ranking',
     'Gradual rollout of the new search ranking model.', TRUE, 25),
    ('dark-mode', 'Dark Mode',
     'Experimental dark theme, disabled while under development.', FALSE, 100);
