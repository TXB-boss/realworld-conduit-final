const axios = require('axios');

const API_BASE = 'http://localhost:8082/api';

const userData = {
  user: {
    username: 'testuser',
    email: 'testuser@example.com',
    password: 'password123'
  }
};

const articleTemplates = [
  {
    title: 'Python Machine Learning Basics',
    description: 'Introduction to ML with Python',
    body: 'Machine learning is a branch of artificial intelligence that enables computers to learn from data without being explicitly programmed.',
    tagList: ['python', 'machinelearning', 'ai']
  },
  {
    title: 'Deep Learning with TensorFlow',
    description: 'Build neural networks using TensorFlow',
    body: 'TensorFlow is an end-to-end open-source platform for machine learning, providing a comprehensive ecosystem of tools, libraries, and community resources.',
    tagList: ['tensorflow', 'deeplearning', 'ai']
  },
  {
    title: 'Natural Language Processing',
    description: 'Working with text data in NLP',
    body: 'Natural language processing is a subfield of linguistics, computer science, and artificial intelligence concerned with the interactions between computers and human language.',
    tagList: ['nlp', 'python', 'ai']
  },
  {
    title: 'Computer Vision Applications',
    description: 'Image processing and computer vision',
    body: 'Computer vision is an interdisciplinary scientific field that deals with how computers can gain high-level understanding from digital images or videos.',
    tagList: ['computervision', 'opencv', 'ai']
  },
  {
    title: 'Reinforcement Learning',
    description: 'Learn reinforcement learning concepts',
    body: 'Reinforcement learning is an area of machine learning concerned with how intelligent agents ought to take actions in an environment to maximize cumulative reward.',
    tagList: ['reinforcementlearning', 'ai', 'python']
  },
  {
    title: 'Data Visualization with Matplotlib',
    description: 'Create beautiful data visualizations',
    body: 'Matplotlib is a comprehensive library for creating static, animated, and interactive visualizations in Python.',
    tagList: ['matplotlib', 'datavisualization', 'python']
  },
  {
    title: 'Pandas for Data Analysis',
    description: 'Data manipulation with Pandas',
    body: 'Pandas is an open-source, BSD-licensed library providing high-performance, easy-to-use data structures and data analysis tools for Python.',
    tagList: ['pandas', 'dataanalysis', 'python']
  },
  {
    title: 'Scikit-Learn Tutorial',
    description: 'Machine learning with Scikit-Learn',
    body: 'Scikit-learn is a free software machine learning library for the Python programming language.',
    tagList: ['scikitlearn', 'machinelearning', 'python']
  },
  {
    title: 'Keras Neural Networks',
    description: 'Build NNs with Keras',
    body: 'Keras is a deep learning API written in Python, running on top of the machine learning platform TensorFlow.',
    tagList: ['keras', 'neuralnetworks', 'deeplearning']
  },
  {
    title: 'Docker Compose for Devs',
    description: 'Multi-container apps with Docker Compose',
    body: 'Compose is a tool for defining and running multi-container Docker applications.',
    tagList: ['docker', 'devops', 'compose']
  },
  {
    title: 'Kubernetes Deployments',
    description: 'Deploy apps on Kubernetes',
    body: 'Kubernetes is an open-source container orchestration platform designed to automate deploying, scaling, and operating application containers.',
    tagList: ['kubernetes', 'devops', 'deployment']
  },
  {
    title: 'CI/CD with GitHub Actions',
    description: 'Automate workflows with GitHub Actions',
    body: 'GitHub Actions is a continuous integration and continuous delivery (CI/CD) platform that allows you to automate your build, test, and deployment pipeline.',
    tagList: ['github', 'ci-cd', 'devops']
  },
  {
    title: 'Infrastructure as Code',
    description: 'Manage infrastructure with code',
    body: 'Infrastructure as code is the process of managing and provisioning computer data centers through machine-readable definition files.',
    tagList: ['iac', 'terraform', 'devops']
  },
  {
    title: 'AWS Cloud Services',
    description: 'Introduction to AWS',
    body: 'Amazon Web Services is a subsidiary of Amazon that provides on-demand cloud computing platforms and APIs to individuals, companies, and governments.',
    tagList: ['aws', 'cloud', 'devops']
  },
  {
    title: 'Azure DevOps Guide',
    description: 'Microsoft Azure DevOps',
    body: 'Azure DevOps is a Microsoft product that provides version control, reporting, requirements management, project management, automated builds, testing and release management.',
    tagList: ['azure', 'devops', 'microsoft']
  },
  {
    title: 'GCP Fundamentals',
    description: 'Google Cloud Platform basics',
    body: 'Google Cloud Platform, offered by Google, is a suite of cloud computing services that runs on the same infrastructure that Google uses internally for its end-user products.',
    tagList: ['gcp', 'cloud', 'google']
  },
  {
    title: 'Serverless Architecture',
    description: 'Build serverless applications',
    body: 'Serverless computing is a cloud computing execution model in which the cloud provider allocates machine resources on demand.',
    tagList: ['serverless', 'lambda', 'cloud']
  },
  {
    title: 'Microservices Design',
    description: 'Designing microservices',
    body: 'Microservices architecture is an approach in which a single application is built as a collection of small, independent services.',
    tagList: ['microservices', 'architecture', 'design']
  },
  {
    title: 'Event-Driven Architecture',
    description: 'Build event-driven systems',
    body: 'Event-driven architecture is a software architecture paradigm promoting the production, detection, consumption of, and reaction to events.',
    tagList: ['events', 'architecture', 'design']
  },
  {
    title: 'RESTful API Design',
    description: 'Best practices for API design',
    body: 'REST is an architectural style for designing networked applications, where resources are accessed using standard HTTP methods.',
    tagList: ['api', 'rest', 'design']
  },
  {
    title: 'GraphQL API Design',
    description: 'Designing GraphQL APIs',
    body: 'GraphQL is an open-source data query and manipulation language for APIs, and a runtime for fulfilling queries with existing data.',
    tagList: ['graphql', 'api', 'design']
  },
  {
    title: 'Web Security Essentials',
    description: 'Secure your web applications',
    body: 'Web security refers to the practice of protecting web applications, services, and servers from security threats.',
    tagList: ['security', 'web', 'bestpractices']
  },
  {
    title: 'OWASP Top 10',
    description: 'Most critical web security risks',
    body: 'The OWASP Top 10 is a standard awareness document for developers and web application security.',
    tagList: ['owasp', 'security', 'bestpractices']
  },
  {
    title: 'SSL/TLS Certificates',
    description: 'Secure communication with SSL',
    body: 'SSL and TLS are cryptographic protocols that provide secure communications over a computer network.',
    tagList: ['ssl', 'tls', 'security']
  },
  {
    title: 'Cross-Site Scripting',
    description: 'Prevent XSS attacks',
    body: 'Cross-site scripting is a type of security vulnerability typically found in web applications.',
    tagList: ['xss', 'security', 'web']
  },
  {
    title: 'SQL Injection Prevention',
    description: 'Protect against SQLi',
    body: 'SQL injection is a code injection technique that might destroy your database.',
    tagList: ['sqlinjection', 'security', 'database']
  },
  {
    title: 'CORS Explained',
    description: 'Understanding CORS',
    body: 'Cross-Origin Resource Sharing is an HTTP-header based mechanism that allows a server to indicate any origins other than its own.',
    tagList: ['cors', 'web', 'security']
  },
  {
    title: 'JWT Authentication',
    description: 'JSON Web Tokens for auth',
    body: 'JSON Web Token is an open standard used to share security information between two parties — a client and a server.',
    tagList: ['jwt', 'authentication', 'security']
  },
  {
    title: 'Session Management',
    description: 'Secure session handling',
    body: 'Session management is the process of securing multiple requests to a service from the same user or entity.',
    tagList: ['session', 'authentication', 'security']
  },
  {
    title: 'Penetration Testing',
    description: 'Ethical hacking basics',
    body: 'A penetration test is an authorized simulated cyberattack on a computer system to evaluate the security of the system.',
    tagList: ['pentesting', 'security', 'ethicalhacking']
  },
  {
    title: 'Web Application Firewalls',
    description: 'Protect apps with WAF',
    body: 'A web application firewall is a specific form of application firewall that filters, monitors, and blocks HTTP traffic to and from a web service.',
    tagList: ['waf', 'security', 'web']
  },
  {
    title: 'Container Security',
    description: 'Secure containerized apps',
    body: 'Container security is the process of implementing security tools and policies to ensure all containers are running as intended.',
    tagList: ['container', 'security', 'docker']
  },
  {
    title: 'Cloud Security Basics',
    description: 'Secure your cloud infrastructure',
    body: 'Cloud security is a collection of security measures designed to protect cloud-based infrastructure, applications, and data.',
    tagList: ['cloud', 'security', 'bestpractices']
  },
  {
    title: 'Secure Coding Practices',
    description: 'Write secure code',
    body: 'Secure coding is the practice of developing computer software in a way that guards against the accidental introduction of security vulnerabilities.',
    tagList: ['security', 'coding', 'bestpractices']
  },
  {
    title: 'Dependency Scanning',
    description: 'Check for vulnerable dependencies',
    body: 'Dependency scanning is the automated process of identifying vulnerabilities in the open-source components used within your software.',
    tagList: ['security', 'dependencies', 'devops']
  },
  {
    title: 'Secret Management',
    description: 'Manage secrets securely',
    body: 'Secret management refers to the process of securely storing and tightly controlling access to passwords, tokens, keys, and other secrets.',
    tagList: ['security', 'secrets', 'devops']
  },
  {
    title: 'Zero Trust Architecture',
    description: 'Zero trust security model',
    body: 'Zero trust is a security framework requiring all users, whether in or outside the organization\'s network, to be authenticated, authorized, and continuously validated.',
    tagList: ['zerotrust', 'security', 'architecture']
  },
  {
    title: 'Security Automation',
    description: 'Automate security tasks',
    body: 'Security automation is the use of technology to perform security operations with reduced human assistance.',
    tagList: ['security', 'automation', 'devops']
  },
  {
    title: 'Incident Response Planning',
    description: 'Prepare for security incidents',
    body: 'Incident response is an organized approach to addressing and managing the aftermath of a security breach or cyberattack.',
    tagList: ['security', 'incidentresponse', 'bestpractices']
  },
  {
    title: 'Threat Modeling',
    description: 'Identify potential threats',
    body: 'Threat modeling is a process by which potential threats can be identified, enumerated, and prioritized.',
    tagList: ['threatmodeling', 'security', 'design']
  },
  {
    title: 'Code Reviews for Security',
    description: 'Security-focused code reviews',
    body: 'Secure code review is the process of auditing the source code of an application to verify that the proper security controls are present.',
    tagList: ['security', 'codereview', 'bestpractices']
  },
  {
    title: 'DevSecOps Introduction',
    description: 'Integrate security into DevOps',
    body: 'DevSecOps is the practice of integrating security testing at every phase of the software development life cycle.',
    tagList: ['devsecops', 'devops', 'security']
  },
  {
    title: 'Compliance and Governance',
    description: 'Security compliance basics',
    body: 'Security compliance is a set of processes and procedures that align an organization\'s information security practices with business requirements.',
    tagList: ['compliance', 'security', 'governance']
  },
  {
    title: 'Security Monitoring',
    description: 'Monitor for security events',
    body: 'Security monitoring is the automated collection and analysis of security events to detect and prevent threats.',
    tagList: ['monitoring', 'security', 'devops']
  },
  {
    title: 'Log Management',
    description: 'Collect and analyze logs',
    body: 'Log management is a process that combines policies, procedures, and practices to effectively manage huge amounts of logs.',
    tagList: ['logging', 'monitoring', 'devops']
  },
  {
    title: 'SIEM Fundamentals',
    description: 'Security Information and Event Management',
    body: 'SIEM is an approach to security management that combines SIM and SEM functions into one security management system.',
    tagList: ['siem', 'security', 'monitoring']
  },
  {
    title: 'Network Security Basics',
    description: 'Protect your network',
    body: 'Network security consists of policies and practices adopted to prevent and monitor unauthorized access, misuse, or denial of a computer network.',
    tagList: ['network', 'security', 'bestpractices']
  },
  {
    title: 'Firewall Configuration',
    description: 'Set up and configure firewalls',
    body: 'A firewall is a network security device that monitors and filters incoming and outgoing network traffic based on an organization\'s previously established security policies.',
    tagList: ['firewall', 'network', 'security']
  },
  {
    title: 'VPN Technology',
    description: 'Virtual Private Networks',
    body: 'A virtual private network extends a private network across a public network and enables users to send and receive data across shared or public networks.',
    tagList: ['vpn', 'network', 'security']
  },
  {
    title: 'Identity and Access',
    description: 'IAM best practices',
    body: 'Identity and access management is a framework of policies and technologies to ensure that the right people have appropriate access to technology resources.',
    tagList: ['iam', 'identity', 'security']
  },
  {
    title: 'Multi-Factor Auth',
    description: 'Implement MFA',
    body: 'Multi-factor authentication is an electronic authentication method in which a user is granted access only after successfully presenting two or more pieces of evidence.',
    tagList: ['mfa', 'authentication', 'security']
  }
];

const api = axios.create({
  baseURL: API_BASE,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

let authToken = null;

async function registerUser() {
  try {
    console.log('注册用户...');
    const response = await api.post('/users', userData);
    console.log('✓ 用户注册成功');
    return response.data.user.token;
  } catch (error) {
    if (error.response?.status === 409) {
      console.log('用户已存在，尝试登录...');
      return await loginUser();
    }
    throw error;
  }
}

async function loginUser() {
  console.log('用户登录...');
  const loginData = {
    user: {
      email: userData.user.email,
      password: userData.user.password
    }
  };
  const response = await api.post('/users/login', loginData);
  console.log('✓ 用户登录成功');
  return response.data.user.token;
}

async function createArticle(articleData, index) {
  try {
    const response = await api.post(
      '/articles',
      { article: articleData },
      {
        headers: {
          'Authorization': `Token ${authToken}`
        }
      }
    );
    console.log(`✓ 文章 ${index + 1}/${articleTemplates.length} 创建成功: "${articleData.title}"`);
    return response.data;
  } catch (error) {
    console.error(`✗ 文章 ${index + 1} 创建失败:`, error.response?.data || error.message);
    throw error;
  }
}

async function main() {
  try {
    console.log('========================================');
    console.log('开始初始化数据...');
    console.log('========================================\n');

    authToken = await loginUser();
    console.log('');

    console.log(`开始创建 ${articleTemplates.length} 篇文章...\n`);
    for (let i = 0; i < articleTemplates.length; i++) {
      await createArticle(articleTemplates[i], i);
      await new Promise(resolve => setTimeout(resolve, 100));
    }

    console.log('\n========================================');
    console.log('✓ 所有数据创建完成！');
    console.log(`- 用户名: ${userData.user.username}`);
    console.log(`- 邮箱: ${userData.user.email}`);
    console.log(`- 密码: ${userData.user.password}`);
    console.log(`- 文章数: ${articleTemplates.length}`);
    console.log('========================================');
  } catch (error) {
    console.error('\n✗ 发生错误:', error.response?.data || error.message);
    process.exit(1);
  }
}

main();
