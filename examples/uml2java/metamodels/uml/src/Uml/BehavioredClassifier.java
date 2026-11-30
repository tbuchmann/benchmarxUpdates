/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Behaviored Classifier</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.BehavioredClassifier#getInterfaceRealizations <em>Interface Realizations</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getBehavioredClassifier()
 * @model abstract="true"
 * @generated
 */
public interface BehavioredClassifier extends Classifier {
	/**
	 * Returns the value of the '<em><b>Interface Realizations</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.InterfaceRealization}.
	 * It is bidirectional and its opposite is '{@link Uml.InterfaceRealization#getImplementingClassifier <em>Implementing Classifier</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Interface Realizations</em>' containment reference list.
	 * @see Uml.UmlPackage#getBehavioredClassifier_InterfaceRealizations()
	 * @see Uml.InterfaceRealization#getImplementingClassifier
	 * @model opposite="implementingClassifier" containment="true"
	 * @generated
	 */
	EList<InterfaceRealization> getInterfaceRealizations();

} // BehavioredClassifier
